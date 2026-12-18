package com.mycompany.partnerorganizationservice.security;

import lombok.Value;

/**
 * The signed-in user. It plays the role of authentication-services' UserEntity as the security "principal",
 * so the same checks work here: {@code #request.accountId == principal.accountId} in @PreAuthorize and
 * {@code {accountId}} in URLs (AccountIdInterceptor).
 *
 * Where it comes from: this service has no users table, so JwtAuthenticationFilter builds it from the access token
 * that authentication-services signed (its claims cannot be changed without breaking the signature):
 * <ul>
 *   <li>userId    - claim "user_id"; never changes, recorded in the audit log</li>
 *   <li>email     - token subject; stored as created_by / updated_by because it is readable on screen</li>
 *   <li>accountId - claim "account_id"; the tenant. Every query is limited to it</li>
 * </ul>
 */
@Value
public class CurrentUser {
    Long userId;
    String email;
    String accountId;
}
