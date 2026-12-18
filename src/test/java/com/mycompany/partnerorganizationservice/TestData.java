package com.mycompany.partnerorganizationservice;

import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.dto.ProjectRequest;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.enums.OrganizationType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.security.CurrentUser;

import java.time.LocalDate;

/** Small builders shared by the tests. Account "ACC-1" is the signed-in user's account. */
public final class TestData {

    public static final CurrentUser ALICE = new CurrentUser(1L, "alice@acme.com", "ACC-1");

    private TestData() {
    }

    public static PartnerEntity partner(Long id, PartnerStatus status) {
        PartnerEntity partner = new PartnerEntity();
        partner.setId(id);
        partner.setAccountId("ACC-1");
        partner.setOrganizationName("Partner " + id);
        partner.setOrganizationCode("P-" + id);
        partner.setOrganizationType(OrganizationType.NGO);
        partner.setStatus(status);
        partner.setVersion(0L);
        return partner;
    }

    public static ProjectEntity project(Long id, ProjectStatus status) {
        ProjectEntity project = new ProjectEntity();
        project.setId(id);
        project.setAccountId("ACC-1");
        project.setProjectName("Project " + id);
        project.setProjectCode("PR-" + id);
        project.setStatus(status);
        project.setStartDate(LocalDate.of(2026, 1, 1));
        project.setVersion(0L);
        return project;
    }

    public static PartnerRequest partnerRequest(String code) {
        PartnerRequest request = new PartnerRequest();
        request.setOrganizationName("Acme Foundation");
        request.setOrganizationCode(code);
        request.setOrganizationType(OrganizationType.NGO);
        request.setStatus(PartnerStatus.ACTIVE);
        request.setEmail("info@acme.org");
        return request;
    }

    public static ProjectRequest projectRequest(String code, LocalDate start, LocalDate end) {
        ProjectRequest request = new ProjectRequest();
        request.setProjectName("Clean Water");
        request.setProjectCode(code);
        request.setStatus(ProjectStatus.PLANNED);
        request.setStartDate(start);
        request.setEndDate(end);
        return request;
    }
}
