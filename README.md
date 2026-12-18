# Partner Organization Service

Manages **partner organizations**, **projects**, which partner works on which project (**assignments**),
a **dashboard** with statistics, and an **audit log** of every change.

Full endpoint list, request fields and rules: [API.md](API.md).

```
  Client --> Gateway :8080 --> partner-organization-services :8093 --> PostgreSQL (db-partner-organization)
             (API key, JWT,      (JWT again, permission,
              rate limit)         account isolation)
```

## How a request is handled

```
  security/JwtAuthenticationFilter   WHO are you?    verify token with the auth service's PUBLIC key,
                                                     read user_id + email + account_id + authorities into CurrentUser
  security/AccountIdInterceptor      YOUR account?   {accountId} in URL = yours
  controller/*RestController         ALLOWED?        @PreAuthorize: has the permission, and the accountId in the
                                                     body is yours (Super Admin passes the permission check)
  serviceImpl/*ServiceImpl           RULES           unique codes, dates, duplicate assignments, audit log
  repository/ + specification/       DATA            every query is filtered by the account from the token
```

| Folder | What is in it |
|---|---|
| `controller/` | REST endpoints. Thin: check the permission, pass the user to the service |
| `service/`, `serviceImpl/` | business rules, one transaction per call |
| `repository/` | database access; dashboard counts are `GROUP BY` queries |
| `specification/` | builds the WHERE clause of list screens from the filters |
| `entity/` | tables. `AuditModel` = created/updated by/at, `SoftDeleteModel` = is_deleted + version |
| `dto/` | request / response objects; entities are never sent to the client |
| `mapper/` | entity <-> dto |
| `security/` | token check, `CurrentUser` |
| `exception/` | turns errors into JSON (400 / 401 / 403 / 404 / 409) |
| `helper/AuthorizationConstants` | permission names used by `@PreAuthorize` |

## Security rules

- **Multi-tenant, same rules as authentication-services:** the client sends its account id in the URL
  (`/account/{accountId}`) or in the body (`accountId`); it must equal the token's `account_id`, otherwise 403.
- **Where `CurrentUser` comes from:** this service has no users table, so `JwtAuthenticationFilter` builds it from the
  signed access token (`user_id`, `sub` = email, `account_id`). It is the `principal` used in `@PreAuthorize`, like
  `UserEntity` in authentication-services. No call to authentication-services is needed per request.
- A partner / project id of another account answers **404**, exactly like an id that does not exist.
- `ROLE_SUPER_ADMIN` passes every check; everyone else needs the permission (see API.md).
- Revoked tokens (logout) are rejected by the gateway. Like product-service, this service does not read Redis,
  so keep it unreachable from outside.

## Data rules

- Partners and projects are **soft deleted** (`is_deleted`); deleting one also removes its active assignments.
  A deleted record's code can be used again.
- Codes are unique per account, ignoring case (database index + check in the service).
- A partner can have only **one active assignment** per project. Removing it keeps the row as history (`REMOVED`).
- Suspended partners cannot be assigned; cancelled projects cannot get new partners.
- `version` (optimistic locking): saving a record someone else changed in the meantime answers **409**.
- Every create / update / delete / assign / unassign writes an `audit_logs` row in the same transaction,
  with the values before and after as JSON, the user's id and their email at that moment.
  Audit logs can only be read. created_by / updated_by on the tables hold the email, for display.

## Run locally

1. Permissions, on `db-acl` (once): `psql -U postgres -d db-acl -f ../authentication-services/db/2026-12-18_partner-organization-permissions.sql`
   Users get them at their next login.
2. Database (once):
   ```
   createdb -U postgres db-partner-organization
   psql -U postgres -d db-partner-organization -f db/2026-12-18_partner-organization-schema.sql
   ```
3. Start config-server, discovery, authentication-services, gateway-services (restart it: new route), then this service.
4. Swagger UI: http://localhost:8093/swagger-ui.html (paste an access token in "Authorize").

Build and test with JDK 17: `./mvnw test`.
