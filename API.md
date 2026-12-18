# Partner Organization Service — API contract

All calls go through the gateway: `http://localhost:8080/api/v1/...` with headers
`gatewayKey` and `Authorization: Bearer <access token>`.

## Multi-tenancy: the account id (same rules as authentication-services)

Every record belongs to one account. The client sends its own account id (`accountId` from the login response):

| Where | Example | Checked by | Wrong account |
|---|---|---|---|
| in the URL | `GET /api/v1/partners/account/{accountId}` | `AccountIdInterceptor` | 403 |
| in the body | `POST /api/v1/partners` with `"accountId": "ACC-1"` | `@PreAuthorize(... and #request.accountId == principal.accountId)` | 403 |

`principal` is the signed-in user (`CurrentUser`), built from the access token: `user_id`, `sub` (email) and
`account_id` claims. The token is signed by authentication-services, so these values cannot be faked.
An id that belongs to another account answers 404, like an id that does not exist.

## Response format

Success (same as authentication-services):

```json
{ "status": "success", "message": "Partner saved", "data": { ... } }
```

List endpoints take `?isPagedResult=true&pageNo=0&pageSize=10&sortBy=&sortDirection=DESC`. With `isPagedResult=true` (default) `data` is:

```json
{ "content": [], "currentPage": 0, "pageSize": 10, "totalPage": 10, "totalRecord": 100 }
```

With `isPagedResult=false`, `data` is the whole filtered, sorted list (a JSON array).

Error:

```json
{ "status": "error", "code": "400", "message": "Organization code already exists", "timestamp": 1734500000000,
  "errors": { "email": "must be a well-formed email address" } }
```

`errors` is only present for validation errors (field -> message).

| HTTP | When |
|---|---|
| 400 | validation failed, duplicate code, business rule broken (e.g. end date before start date) |
| 401 | no token / invalid token |
| 403 | missing permission |
| 404 | not found, or belongs to another account |
| 409 | someone else changed the record first (`version` is old) |

## List query parameters (every list endpoint)

| Param | Example | Notes |
|---|---|---|
| `isPagedResult` | `true` | `false` returns the whole list, no paging |
| `pageNo` | `0` | 0-based, default 0 |
| `pageSize` | `10` | default 10, max 100 |
| `search` | `acme` | case-insensitive "contains" over the searchable fields |
| `sortBy` | `createdAt` | only the fields listed per endpoint; anything else -> default |
| `sortDirection` | `DESC` | `ASC` or `DESC`, default `DESC` |

## Permissions

`ROLE_SUPER_ADMIN` passes every check. Everyone else needs the permission value in the token's `authorities`.

| Permission | Used by |
|---|---|
| `read-partners` | GET partners |
| `create-partner` / `update-partner` / `delete-partner` | POST / PUT / DELETE partners |
| `read-projects` | GET projects |
| `create-project` / `update-project` / `delete-project` | POST / PUT / DELETE projects |
| `read-partner-projects` | GET assignments |
| `assign-partner-project` / `update-partner-project` / `remove-partner-project` | POST / PUT / DELETE assignments |
| `read-partner-dashboard` | dashboard |
| `read-audit-logs` | audit logs |

## Enums

- `PartnerStatus`: `ACTIVE`, `INACTIVE`, `SUSPENDED`
- `OrganizationType`: `NGO`, `GOVERNMENT`, `PRIVATE`, `ACADEMIC`, `INTERNATIONAL`, `DONOR`, `OTHER`
- `ProjectStatus`: `PLANNED`, `ONGOING`, `COMPLETED`, `ON_HOLD`, `CANCELLED`
- `RelationshipType`: `LEAD_PARTNER`, `IMPLEMENTING_PARTNER`, `FUNDING_PARTNER`, `COLLABORATING_PARTNER`
- `AssignmentStatus`: `ACTIVE`, `REMOVED`
- `AuditAction`: `CREATE`, `UPDATE`, `DELETE`, `ASSIGN`, `UNASSIGN`
- `AuditEntityType`: `PARTNER`, `PROJECT`, `PARTNER_PROJECT`

Dates (`startDate`, `endDate`, `assignedDate`) are `yyyy-MM-dd`. `createdAt` / `updatedAt` / `performedAt` are epoch milliseconds.

## Partners

| Method | Path | Body | `data` |
|---|---|---|---|
| POST | `/api/v1/partners` | PartnerRequest | Partner |
| PUT | `/api/v1/partners/{id}` | PartnerRequest (with `version`) | Partner |
| GET | `/api/v1/partners/account/{accountId}/{id}` | | Partner |
| GET | `/api/v1/partners/account/{accountId}` | | Page of Partner |
| DELETE | `/api/v1/partners/account/{accountId}/{id}` | | `null` (soft delete, also removes its active assignments) |

List filters: `status`, `organizationType`. Search: organizationName, organizationCode, email, contactPerson.
Sort: `organizationName`, `organizationCode`, `status`, `createdAt`, `updatedAt`.

PartnerRequest:

| Field | Rules |
|---|---|
| `accountId` | required, must be the signed-in user's account |
| `organizationName` | required, max 150 |
| `organizationCode` | required, max 50, letters/digits/`-`/`_`, unique in the account |
| `organizationType` | required, OrganizationType |
| `status` | required, PartnerStatus |
| `description` | max 1000 |
| `contactPerson` | max 100 |
| `email` | valid email, max 150 |
| `phone` | max 30 |
| `address` | max 500 |
| `country` | max 100 |
| `website` | max 255 |
| `version` | number, send back the value you loaded (PUT only) |

Partner = all request fields + `id`, `version`, `createdBy`, `createdAt`, `updatedBy`, `updatedAt`.

## Projects

| Method | Path | Body | `data` |
|---|---|---|---|
| POST | `/api/v1/projects` | ProjectRequest | Project |
| PUT | `/api/v1/projects/{id}` | ProjectRequest (with `version`) | Project |
| GET | `/api/v1/projects/account/{accountId}/{id}` | | Project |
| GET | `/api/v1/projects/account/{accountId}` | | Page of Project |
| DELETE | `/api/v1/projects/account/{accountId}/{id}` | | `null` (soft delete, also removes its active assignments) |

List filters: `status`, `startDateFrom`, `startDateTo` (project start date in this range), `partnerId` (projects that
partner is actively assigned to). Search: projectName, projectCode.
Sort: `projectName`, `projectCode`, `status`, `startDate`, `endDate`, `budget`, `createdAt`.

ProjectRequest:

| Field | Rules |
|---|---|
| `accountId` | required, must be the signed-in user's account |
| `projectName` | required, max 150 |
| `projectCode` | required, max 50, letters/digits/`-`/`_`, unique in the account |
| `status` | required, ProjectStatus |
| `startDate` | required |
| `endDate` | optional, not before `startDate` |
| `budget` | optional, >= 0 |
| `fundingSource` | max 150 |
| `location` | max 255 |
| `description` | max 1000 |
| `version` | PUT only |

Project = all request fields + `id`, `version`, `createdBy`, `createdAt`, `updatedBy`, `updatedAt`.

## Partner-project assignments

| Method | Path | Body | `data` |
|---|---|---|---|
| POST | `/api/v1/partner-projects` | AssignmentRequest | Assignment |
| PUT | `/api/v1/partner-projects` | AssignmentRequest | Assignment |
| DELETE | `/api/v1/partner-projects/account/{accountId}/partners/{partnerId}/projects/{projectId}` | | `null` (status -> REMOVED, history kept) |
| GET | `/api/v1/partners/account/{accountId}/{partnerId}/projects` | | Page of Assignment (active only) |
| GET | `/api/v1/projects/account/{accountId}/{projectId}/partners` | | Page of Assignment (active only) |
| GET | `/api/v1/partner-projects/account/{accountId}` | | Page of Assignment |

`/partner-projects/account/{accountId}` filters: `partnerId`, `projectId`, `relationshipType`, `status` (default `ACTIVE`).
Search (all assignment lists): partner name/code, project name/code. Filter `relationshipType` works on all three lists.
Sort: `assignedDate`, `relationshipType`, `createdAt`.

AssignmentRequest: `accountId` (required, the user's account), `partnerId` and `projectId` (required; identify the
assignment), `relationshipType` (required), `assignedDate` (optional, default today), `remarks` (max 500).

Assignment: `id`, `partnerId`, `partnerName`, `partnerCode`, `projectId`, `projectName`, `projectCode`,
`relationshipType`, `assignedDate`, `remarks`, `status`, `createdBy`, `createdAt`, `updatedAt`.

## Dashboard

| Path | `data` |
|---|---|
| GET `/api/v1/partner-dashboard/account/{accountId}/overview` | `{ totalPartners, activePartners, inactivePartners, suspendedPartners, totalProjects, plannedProjects, ongoingProjects, completedProjects, onHoldProjects, cancelledProjects }` |
| GET `/api/v1/partner-dashboard/account/{accountId}/project-statistics` | `{ byStatus: [{ label, count }], byPartner: [{ partnerId, partnerName, count }] }` (byPartner = top 10 by active projects) |
| GET `/api/v1/partner-dashboard/account/{accountId}/recent` | `{ recentPartners: Partner[5], recentProjects: Project[5] }` |

## Audit logs (read only)

GET `/api/v1/audit-logs/account/{accountId}` — filters `entityType`, `action`, `entityId`, `performedById`; search: performedBy (email).
Sort: `performedAt` (default DESC).

AuditLog: `id`, `entityType`, `entityId`, `action`, `oldValues` (JSON string or null), `newValues` (JSON string or null),
`performedById` (user id from the token, never changes), `performedBy` (email at the time of the change), `performedAt`.
