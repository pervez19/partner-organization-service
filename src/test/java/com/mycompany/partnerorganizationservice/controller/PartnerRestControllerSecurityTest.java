package com.mycompany.partnerorganizationservice.controller;

import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.ListFilters.PartnerFilter;
import com.mycompany.partnerorganizationservice.exception.DataNotFoundException;
import com.mycompany.partnerorganizationservice.security.AccountIdInterceptor;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.security.SecurityConfiguration;
import com.mycompany.partnerorganizationservice.service.PartnerService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The real security chain with real signed tokens: 401 without a valid token, 403 without the permission,
 * and the account always taken from the token.
 */
@WebMvcTest(PartnerRestController.class)
@Import({SecurityConfiguration.class, AccountIdInterceptor.class})
class PartnerRestControllerSecurityTest {

    // The test plays authentication-services: it signs tokens with its own key and gives the service the public half.
    private static final KeyPair AUTH_KEYS = newKeyPair();
    private static final KeyPair OTHER_KEYS = newKeyPair();

    @DynamicPropertySource
    static void publicKey(DynamicPropertyRegistry registry) {
        registry.add("applications.jwtConfig.publicKey",
                () -> Base64.getEncoder().encodeToString(AUTH_KEYS.getPublic().getEncoded()));
    }

    @Autowired
    private MockMvc mvc;

    @MockBean
    private PartnerService partnerService;

    @MockBean
    private com.mycompany.partnerorganizationservice.service.PartnerProjectService partnerProjectService;

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/api/v1/partners/account/ACC-1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("401"));
    }

    @Test
    void tokenSignedBySomeoneElseIs401() throws Exception {
        String forged = token(OTHER_KEYS, Map.of("account_id", "ACC-1", "authorities", List.of("ROLE_SUPER_ADMIN")));

        mvc.perform(get("/api/v1/partners/account/ACC-1").header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshTokenIs401() throws Exception {
        String refresh = token(AUTH_KEYS, Map.of("account_id", "ACC-1", "token_type", "refresh"));

        mvc.perform(get("/api/v1/partners/account/ACC-1").header("Authorization", "Bearer " + refresh))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithoutAccountIs401() throws Exception {
        String noAccount = token(AUTH_KEYS, Map.of("authorities", List.of("read-partners")));

        mvc.perform(get("/api/v1/partners/account/ACC-1").header("Authorization", "Bearer " + noAccount))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithoutUserIdIs401() throws Exception {
        // tokens issued before authentication-services added user_id; the frontend refreshes and retries
        String oldToken = token(AUTH_KEYS, Map.of("account_id", "ACC-1", "authorities", List.of("read-partners")), false);

        mvc.perform(get("/api/v1/partners/account/ACC-1").header("Authorization", "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingPermissionIs403() throws Exception {
        String projectsOnly = userToken("read-projects");

        mvc.perform(get("/api/v1/partners/account/ACC-1").header("Authorization", "Bearer " + projectsOnly))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("403"));
        mvc.perform(delete("/api/v1/partners/account/ACC-1/1").header("Authorization", "Bearer " + userToken("read-partners")))
                .andExpect(status().isForbidden());
        verify(partnerService, never()).delete(any(), any());
    }

    @Test
    void ownAccountInTheUrlIsAllowed() throws Exception {
        when(partnerService.findAll(eq("ACC-1"), any(PartnerFilter.class), any(PageQuery.class)))
                .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0, true, true));

        mvc.perform(get("/api/v1/partners/account/ACC-1?page=0&size=10")
                        .header("Authorization", "Bearer " + userToken("read-partners")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    void anotherAccountInTheUrlIs403() throws Exception {
        // the user of ACC-1 changes the URL to ACC-2: AccountIdInterceptor stops it before the controller runs
        mvc.perform(get("/api/v1/partners/account/ACC-2").header("Authorization", "Bearer " + userToken("read-partners")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/partners/account/ACC-2/1").header("Authorization", "Bearer " + superAdminToken()))
                .andExpect(status().isForbidden());

        verify(partnerService, never()).findAll(any(), any(), any());
        verify(partnerService, never()).delete(any(), any());
    }

    @Test
    void anotherAccountInTheBodyIs403() throws Exception {
        String body = """
                { "accountId": "ACC-2", "organizationName": "Acme", "organizationCode": "ACME",
                  "organizationType": "NGO", "status": "ACTIVE" }
                """;

        mvc.perform(post("/api/v1/partners").header("Authorization", "Bearer " + userToken("create-partner"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        verify(partnerService, never()).create(any(), any());
    }

    @Test
    void ownAccountInTheBodyIsAllowed() throws Exception {
        String body = """
                { "accountId": "ACC-1", "organizationName": "Acme", "organizationCode": "ACME",
                  "organizationType": "NGO", "status": "ACTIVE" }
                """;
        when(partnerService.create(any(), any())).thenReturn(new com.mycompany.partnerorganizationservice.dto.PartnerDTO());

        mvc.perform(post("/api/v1/partners").header("Authorization", "Bearer " + userToken("create-partner"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        verify(partnerService).create(eq(new CurrentUser(1L, "alice@acme.com", "ACC-1")), any());
    }

    @Test
    void superAdminPassesEveryPermissionCheck() throws Exception {
        mvc.perform(delete("/api/v1/partners/account/ACC-1/1").header("Authorization", "Bearer " + superAdminToken()))
                .andExpect(status().isOk());

        verify(partnerService).delete(new CurrentUser(1L, "alice@acme.com", "ACC-1"), 1L);
    }

    @Test
    void partnerOfAnotherAccountIs404() throws Exception {
        when(partnerService.findById("ACC-1", 7L)).thenThrow(new DataNotFoundException("Partner not found: 7"));

        mvc.perform(get("/api/v1/partners/account/ACC-1/7").header("Authorization", "Bearer " + userToken("read-partners")))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyIs400WithAnErrorPerField() throws Exception {
        String body = """
                { "accountId": "ACC-1", "organizationName": "", "organizationCode": "has spaces", "organizationType": "NGO",
                  "status": "ACTIVE", "email": "not-an-email" }
                """;

        mvc.perform(post("/api/v1/partners").header("Authorization", "Bearer " + userToken("create-partner"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.organizationName").exists())
                .andExpect(jsonPath("$.errors.organizationCode").exists())
                .andExpect(jsonPath("$.errors.email").exists());
        verify(partnerService, never()).create(any(), any());
    }

    @Test
    void unknownEnumValueIs400() throws Exception {
        String body = """
                { "accountId": "ACC-1", "organizationName": "Acme", "organizationCode": "ACME", "organizationType": "ALIENS", "status": "ACTIVE" }
                """;

        mvc.perform(post("/api/v1/partners").header("Authorization", "Bearer " + userToken("create-partner"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    private static String superAdminToken() {
        return token(AUTH_KEYS, Map.of("account_id", "ACC-1", "authorities", List.of("ROLE_SUPER_ADMIN")));
    }

    private static String userToken(String... permissions) {
        return token(AUTH_KEYS, Map.of("account_id", "ACC-1", "authorities", List.of(permissions)));
    }

    private static String token(KeyPair keys, Map<String, Object> claims) {
        return token(keys, claims, true);
    }

    private static String token(KeyPair keys, Map<String, Object> claims, boolean withUserId) {
        Map<String, Object> allClaims = new HashMap<>(claims);
        if (withUserId) {
            allClaims.put("user_id", 1L);
        }
        return Jwts.builder()
                .setClaims(allClaims)
                .setSubject("alice@acme.com")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(keys.getPrivate(), SignatureAlgorithm.RS256)
                .compact();
    }

    private static KeyPair newKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
