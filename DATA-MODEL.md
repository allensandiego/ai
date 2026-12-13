# Data Model

This document describes the entities and relationships for the Job Board MVP. Define the database objects in `src/main/resources/schema.sql` and seeded and sample data in `src/main/resources/data.sql`. These files intentionally contain only starter comments and should be implemented as part of the product.

## Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : assigned_to
    ROLES ||--o{ ROLE_PERMISSIONS : grants
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : included_in

    USERS ||--o| CANDIDATE_PROFILES : has
    CANDIDATE_PROFILES ||--o{ WORK_EXPERIENCES : records
    CANDIDATE_PROFILES o|--o{ CANDIDATE_ADDRESSES : has
    EMPLOYER_PROFILES ||--o{ JOBS : lists
    CANDIDATE_PROFILES ||--o{ APPLICATIONS : submits
    JOBS ||--o{ APPLICATIONS : receives

    USERS {
        bigint id PK
        string username UK
        string password
        boolean enabled
        timestamp created_at
        timestamp updated_at
    }
    ROLES {
        bigint id PK
        string code UK
        string name UK
        boolean enabled
    }
    USER_ROLES {
        bigint id PK
        bigint user_id FK
        bigint role_id FK
        boolean enabled
    }
    PERMISSIONS {
        bigint id PK
        string code UK
        string name UK
        string path
        boolean enabled
    }
    ROLE_PERMISSIONS {
        bigint id PK
        bigint role_id FK
        bigint permission_id FK
        boolean enabled
    }
    CANDIDATE_PROFILES {
        bigint id PK
        bigint user_id FK, UK
        string first_name
        string middle_name
        string last_name
        string preferred_name
        string contact_email
        string phone_number
        string professional_headline
        string professional_summary
        string linkedin_url
        string portfolio_url
        string desired_employment_type
        string preferred_workplace_type
        timestamp created_at
        timestamp updated_at
    }
    WORK_EXPERIENCES {
        bigint id PK
        bigint candidate_profile_id FK
        string employer_name
        string job_title
        date start_date
        date end_date
        string description
        timestamp created_at
        timestamp updated_at
    }
    EMPLOYER_PROFILES {
        bigint id PK
        string display_name
        string company_name
        string company_description
        string website_url
        string industry
        string company_size
        string organization_type
        timestamp created_at
        timestamp updated_at
    }
    CANDIDATE_ADDRESSES {
        bigint id PK
        bigint candidate_profile_id FK
        string address_type
        string label
        string address_line_1
        string address_line_2
        string locality
        string administrative_area
        string postal_code
        string country_code
        boolean is_primary
        timestamp created_at
        timestamp updated_at
    }
    JOBS {
        bigint id PK
        bigint employer_profile_id FK
        string title
        string description
        string location
        string employment_type
        string status
        timestamp published_at
        timestamp created_at
        timestamp updated_at
    }
    APPLICATIONS {
        bigint id PK
        bigint candidate_profile_id FK
        bigint job_id FK
        string cover_letter
        decimal expected_salary_amount
        string expected_salary_currency
        string expected_salary_period
        string status
        timestamp submitted_at
        timestamp updated_at
    }
```

## Relationships and Constraints

- **User ↔ Role:** many-to-many through `user_roles`. Keep the existing unique constraint on `(user_id, role_id)`. The job-board roles are `ROLE_CANDIDATE` and `ROLE_ADMIN`; do not create an employer account role.
- **Role ↔ Permission:** many-to-many through `role_permissions`, using the existing unique constraint on `(role_id, permission_id)`.
- **User → CandidateProfile:** zero or one profile per user; a candidate account should have one before applying.
- **CandidateProfile → CandidateAddress:** one candidate profile can own zero or more address records. Addresses are private candidate data.
- **CandidateProfile → WorkExperience:** one candidate profile has zero or more work-experience records. Each record belongs to exactly one candidate profile.
- **EmployerProfile → Job:** one public employer profile is associated with zero or more seeded job postings. Employer profiles and jobs are read-only application content, not employer-owned accounts.
- **CandidateProfile → Application:** one candidate profile submits zero or more applications.
- **Job → Application:** one job receives zero or more applications.
- **Application uniqueness:** enforce a unique constraint on `(candidate_profile_id, job_id)` to prevent duplicate applications even under concurrent requests.

Candidate profiles are optional one-to-one extensions of the shared `users` account. Employer profiles are public company records with no associated login account. A user must not gain access to another candidate's records by supplying a profile, address, work-experience, or application ID.

## Entity Fields

### Identity Entities

Implement `users`, `roles`, `user_roles`, `permissions`, and `role_permissions` in `src/main/resources/schema.sql` as shown in the ER diagram. Seed `ROLE_CANDIDATE` and `ROLE_ADMIN`; newly registered accounts receive `ROLE_CANDIDATE`. Do not seed or implement employer login accounts. The shared `users` account uses a username and encoded password; profile contact email is separate and does not imply an account email field. Keep the existing authentication flow compatible with the account model.

### CandidateProfile

- `id`: primary key.
- `user_id`: required unique foreign key to `users.id`.
- `first_name`, `last_name`: required legal name fields. `middle_name` and `preferred_name` are optional.
- `contact_email`: required valid contact email; it is profile contact information, separate from the existing username-based login.
- `phone_number`: optional contact number.
- `professional_headline`, `professional_summary`: optional short introduction and professional overview.
- `linkedin_url`, `portfolio_url`: optional validated profile links.
- `desired_employment_type`: optional controlled preference such as `FULL_TIME`, `PART_TIME`, `CONTRACT`, or `TEMPORARY`.
- `preferred_workplace_type`: optional controlled preference: `ONSITE`, `HYBRID`, or `REMOTE`.
- `created_at`, `updated_at`: timestamps.

Do not collect date of birth, government identifiers, or other sensitive demographic data for this product. Candidate contact details and addresses are private and visible only to the candidate.

### WorkExperience

- `id`: primary key.
- `candidate_profile_id`: required foreign key to `candidate_profiles.id`.
- `employer_name`, `job_title`, `start_date`: required.
- `end_date`: nullable for a current role; when present, it must not precede `start_date`.
- `description`: optional summary of responsibilities and accomplishments.
- `created_at`, `updated_at`: timestamps.

Do not store `years_experience` or duplicate a current employer/title on `candidate_profiles`. Derive total experience from the union of the work-experience date intervals so concurrent or overlapping records are not double-counted. Treat a null `end_date` as the date the experience is calculated.

### EmployerProfile

- `id`: primary key.
- `display_name`: required public employer name.
- `company_name`: optional legal company name.
- `company_description`: optional public description.
- `website_url`: optional validated public website URL.
- `industry`: optional industry label.
- `company_size`: optional controlled employee-count band, such as `1-10`, `11-50`, `51-200`, `201-500`, `501-1000`, or `1001+`.
- `organization_type`: optional controlled value: `PRIVATE`, `PUBLIC`, `NON_PROFIT`, `GOVERNMENT`, `STAFFING_AGENCY`, or `OTHER`.
- `created_at`, `updated_at`: timestamps.

Employer profiles are public seeded content, not user accounts. The application provides no employer registration, profile editing, private contact details, or employer-side management workflows. Public job pages may show the display name, company name, description, website, industry, size, and organization type.

### CandidateAddress

- `id`: primary key.
- `candidate_profile_id`: required foreign key to `candidate_profiles.id`.
- `address_type`: required controlled value such as `HOME` or `MAILING`.
- `label`: optional user-defined label.
- `address_line_1`, `locality`, `country_code`: required.
- `address_line_2`, `administrative_area`, `postal_code`: optional as appropriate to the country.
- `country_code`: ISO 3166-1 alpha-2 code.
- `is_primary`: required boolean, default false; a profile may have at most one primary address.
- `created_at`, `updated_at`: timestamps.

Candidate addresses are private profile data and must not be exposed on public pages or to other candidates.

### Job

- `id`: primary key.
- `employer_profile_id`: required foreign key to the associated seeded employer profile.
- `title`, `description`, `location`: required listing fields.
- `employment_type`: required controlled value, such as `FULL_TIME`, `PART_TIME`, `CONTRACT`, or `TEMPORARY`.
- `status`: required controlled value: `DRAFT`, `PUBLISHED`, or `CLOSED`.
- `published_at`: nullable until first published; set when the job is published.
- `created_at`, `updated_at`: timestamps.

Only `PUBLISHED` jobs are visible to visitors and candidates. Draft and closed jobs are retained as seed data but are not exposed in public listings or details. Employer profiles and job postings are not editable through the application.

### Application

- `id`: primary key.
- `candidate_profile_id`: required foreign key to the applying candidate.
- `job_id`: required foreign key to the job.
- `cover_letter`: optional text.
- `expected_salary_amount`: optional non-negative decimal amount expected for this specific job.
- `expected_salary_currency`: required ISO 4217 three-letter code when an expected salary amount is provided; null when no amount is provided.
- `expected_salary_period`: required when an expected salary amount is provided; one of `HOUR`, `DAY`, `MONTH`, or `YEAR`; null when no amount is provided.
- `submitted_at`, `updated_at`: timestamps.
- Unique `(candidate_profile_id, job_id)` constraint.

Employer-side application review and status changes are outside this product. The candidate's own application list uses the submission timestamp to show that an application was submitted.

## Implementation Notes

- Use foreign keys and database uniqueness constraints in addition to application-level validation.
- Enforce at most one primary candidate address per profile in the application/service layer.
- Validate that work-experience end dates are not before start dates and calculate experience from merged date intervals.
- Keep application compensation fields together; reject an amount without both currency and pay period, or currency/pay period without an amount.
- Index `jobs.status`, `jobs.location`, `jobs.employment_type`, `jobs.employer_profile_id`, `candidate_addresses.candidate_profile_id`, `applications.job_id`, and `applications.candidate_profile_id` where appropriate for listing, filtering, and candidate-owned queries.
- Prefer a restrictive delete policy for jobs and profiles so existing applications are not accidentally orphaned. Job lifecycle status is supplied by seed data; jobs with applications must not be deleted.
- Store enum values consistently and validate them at the application boundary.
- Seed at least 10 public employer profiles and 40 job postings, including at least 30 published, 5 draft, and 5 closed jobs. Distribute postings across multiple industries, employment types, and Philippine locations, including remote roles. Use deterministic fictional company and posting data.
