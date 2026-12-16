package com.allensandiego.ai.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "candidate_profiles")
public class CandidateProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "middle_name", length = 100)
    private String middleName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "preferred_name", length = 100)
    private String preferredName;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    @Column(name = "professional_headline", length = 255)
    private String professionalHeadline;

    @Column(name = "professional_summary", length = 4000)
    private String professionalSummary;

    @Column(name = "linkedin_url", length = 500)
    private String linkedinUrl;

    @Column(name = "portfolio_url", length = 500)
    private String portfolioUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "desired_employment_type", length = 30)
    private EmploymentType desiredEmploymentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_workplace_type", length = 30)
    private WorkplaceType preferredWorkplaceType;
}