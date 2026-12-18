package com.mycompany.partnerorganizationservice.helper;

/**
 * Arguments for {@code @PreAuthorize("hasAnyAuthority(" + X + ")")}, same pattern as authentication-services.
 * A Super Admin always passes; everyone else needs the permission value in the token's authorities.
 * The values are added to every account by authentication-services/db/2026-12-18_partner-organization-permissions.sql.
 */
public interface AuthorizationConstants {

    String SUPER_ADMIN = "'ROLE_SUPER_ADMIN', ";

    // PartnerRestController
    String READ_PARTNERS = SUPER_ADMIN + "'read-partners'";
    String CREATE_PARTNER = SUPER_ADMIN + "'create-partner'";
    String UPDATE_PARTNER = SUPER_ADMIN + "'update-partner'";
    String DELETE_PARTNER = SUPER_ADMIN + "'delete-partner'";

    // ProjectRestController
    String READ_PROJECTS = SUPER_ADMIN + "'read-projects'";
    String CREATE_PROJECT = SUPER_ADMIN + "'create-project'";
    String UPDATE_PROJECT = SUPER_ADMIN + "'update-project'";
    String DELETE_PROJECT = SUPER_ADMIN + "'delete-project'";

    // PartnerProjectRestController
    String READ_PARTNER_PROJECTS = SUPER_ADMIN + "'read-partner-projects'";
    String ASSIGN_PARTNER_PROJECT = SUPER_ADMIN + "'assign-partner-project'";
    String UPDATE_PARTNER_PROJECT = SUPER_ADMIN + "'update-partner-project'";
    String REMOVE_PARTNER_PROJECT = SUPER_ADMIN + "'remove-partner-project'";

    // DashboardRestController
    String READ_PARTNER_DASHBOARD = SUPER_ADMIN + "'read-partner-dashboard'";

    // AuditLogRestController
    String READ_AUDIT_LOGS = SUPER_ADMIN + "'read-audit-logs'";
}
