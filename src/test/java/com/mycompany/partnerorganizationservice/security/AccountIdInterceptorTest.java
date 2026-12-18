package com.mycompany.partnerorganizationservice.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerMapping;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Any {accountId} path variable, whatever the URL shape, must be the account of the token's user. */
class AccountIdInterceptorTest {

    private final AccountIdInterceptor interceptor = new AccountIdInterceptor();

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void sameAccountIsAllowed() {
        signInTo("ACC-1");
        assertThat(interceptor.preHandle(requestWith(Map.of("accountId", "ACC-1")), new MockHttpServletResponse(), null)).isTrue();
    }

    @Test
    void otherAccountIsDenied() {
        signInTo("ACC-1");
        assertThatThrownBy(() -> interceptor.preHandle(requestWith(Map.of("accountId", "ACC-2")), new MockHttpServletResponse(), null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void notSignedInIsDenied() {
        assertThatThrownBy(() -> interceptor.preHandle(requestWith(Map.of("accountId", "ACC-1")), new MockHttpServletResponse(), null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void urlWithoutAccountIdIsNotChecked() {
        assertThat(interceptor.preHandle(requestWith(Map.of("id", "5")), new MockHttpServletResponse(), null)).isTrue();
    }

    private static void signInTo(String accountId) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new CurrentUser(1L, "alice@acme.com", accountId), null, List.of()));
    }

    private static MockHttpServletRequest requestWith(Map<String, String> pathVariables) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, pathVariables);
        return request;
    }
}
