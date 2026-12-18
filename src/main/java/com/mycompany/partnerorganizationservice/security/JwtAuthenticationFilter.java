package com.mycompany.partnerorganizationservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Collection;
import java.util.List;

/**
 * Checks the access token again (signature + expiry) with authentication-services' public key, so this service is
 * protected even when called without the gateway. Same as product-service, plus the account id for data isolation.
 * Revocation (logout / deleted user) is checked by the gateway, which owns the Redis deny-list.
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String ACCOUNT_ID_CLAIM = "account_id";
    private static final String USER_ID_CLAIM = "user_id";

    private final JwtParser parser;
    private final String prefix;

    public JwtAuthenticationFilter(@Value("${applications.jwtConfig.publicKey}") String publicKey,
                                   @Value("${applications.jwtConfig.prefix}") String prefix) throws GeneralSecurityException {
        this.parser = Jwts.parserBuilder()
                .setSigningKey(KeyFactory.getInstance("RSA")
                        .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKey))))
                .build();
        this.prefix = prefix + " ";
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(prefix)) {
            try {
                Claims claims = parser.parseClaimsJws(header.substring(prefix.length())).getBody();
                if ("refresh".equals(claims.get("token_type"))) {
                    throw new JwtException("Refresh token cannot be used as access token");
                }
                String accountId = claims.get(ACCOUNT_ID_CLAIM, String.class);
                Long userId = claims.get(USER_ID_CLAIM, Long.class);
                if (userId == null || !StringUtils.hasText(accountId) || !StringUtils.hasText(claims.getSubject())) {
                    // e.g. a token issued before authentication-services added user_id: the frontend refreshes it
                    throw new JwtException("Token has no user or account");
                }
                CurrentUser user = new CurrentUser(userId, claims.getSubject(), accountId);
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(user, null, authorities(claims)));
            } catch (JwtException | IllegalArgumentException ex) {
                // Stay unauthenticated: the entry point answers 401.
                log.warn("Rejected bearer token: {}", ex.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    private static List<SimpleGrantedAuthority> authorities(Claims claims) {
        Object value = claims.get("authorities");
        if (!(value instanceof Collection<?> list)) {
            return List.of();
        }
        return list.stream().map(String::valueOf).map(SimpleGrantedAuthority::new).toList();
    }
}
