package com.allensandiego.ai.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "employer_profiles")
public class EmployerProfile extends BaseEntity {

    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @Column(name = "company_name", length = 200)
    private String companyName;

    @Column(name = "company_description", length = 4000)
    private String companyDescription;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(length = 100)
    private String industry;

    @Column(name = "company_size", length = 20)
    private String companySize;

    @Enumerated(EnumType.STRING)
    @Column(name = "organization_type", length = 30)
    private OrganizationType organizationType;
}