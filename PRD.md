# Product Requirements Document: Candidate Job Board

## Summary

Build a candidate-facing job board where visitors browse public job listings and candidates manage their profiles, apply to jobs, and review their own submissions. Employer profiles and job postings are public read-only content supplied as deterministic seed data.

## Goals

- Let candidates browse and filter published jobs, apply, and track their applications.
- Let candidates maintain their professional profile and work history.
- Enforce candidate authentication and ownership boundaries for profiles, addresses, work history, and applications.
- Provide realistic seeded employer profiles and job postings for browsing and search.

## Non-Goals

- Replicating all features or scale of JobStreet or another commercial job board.
- Employer registration, employer login, job posting management, and applicant review.
- Payments, subscriptions, messaging, notifications, or interview scheduling.
- Resume file uploads, parsing, or LLM-powered matching.
- Availability scheduling or start-date tracking.
- Company/team workspaces, multiple employer seats, or organization administration.
- Social login, external email delivery, or production deployment infrastructure.
- Advanced analytics, recommendation systems, or audit reporting.

## Users

- **Candidate:** browses jobs, maintains a detailed professional profile and addresses, applies to jobs, and views their own applications.
- **Employer profile:** public company information associated with seeded job listings; it is not an authenticated user or an editable account in this product.
- **Administrator:** retains the existing scaffold's administrative role; a new admin-management UI is not part of this product.
- **Visitor:** browses published job listings without signing in.

Newly registered accounts receive the candidate role. Administrative access is separate and must not implicitly grant access to candidate-owned records.

## Existing Scaffold and Constraints

- Java 21, Spring Boot 4.1.1, Spring MVC, Spring Security, Thymeleaf, Spring Data JPA, Bean Validation, Lombok, H2, and CoreUI.
- Reuse the existing authentication/security scaffold and dashboard shell where practical. The starter `schema.sql` and `data.sql` contain only template comments; implement the database schema and seed data as part of the product.
- Extend the existing user and role model rather than introducing a second account system. Only candidate and administrator accounts are required; employers are represented by public company records.
- Use H2 and local seed data; do not require external services.
- Preserve existing authentication behavior unless a change is necessary for the job-board workflows.

## Functional Requirements

### Authenticated Dashboard

- `/dashboard` is the authenticated landing page after a successful login and must not remain the scaffold's blank page.
- Show a role-appropriate dashboard for candidates, with navigation to their core workflows.
- The candidate dashboard provides links to job search, profile management, and application history, and may summarize the candidate's recent submitted applications and dates.
- An administrator receives a neutral dashboard; administrative access does not implicitly grant ownership-based access to candidate data.
- Dashboard content must respect the same role, ownership, and privacy rules as the underlying pages.

### Accounts and Profiles

- Users can register and authenticate through the existing authentication flow.
- New registrations create candidate accounts; no employer registration or employer role is provided.
- A candidate can create and update a professional profile containing legal and preferred names, contact details, a headline and summary, and profile links.
- A candidate can add, edit, and remove separate work-experience records containing employer, job title, start date, optional end date, and an optional description.
- Total experience is derived from the date ranges of the candidate's work-experience records; it is not stored as a candidate-profile field.
- Candidate job preferences include desired employment type and preferred workplace type.
- Employer profiles contain a public display name, optional legal company name, company description, website, industry, company size, and organization type. They are read-only in the application and are supplied by seed data.
- Candidates can manage multiple typed postal addresses on their own profiles. Address fields include address lines, locality, administrative area, postal code, and country code; one address may be marked primary.
- Candidate addresses are private profile data and are never shown on public job pages.
- Validate profile URLs, email addresses, phone fields, controlled preferences, and address country codes. If expected compensation is provided on an application, its amount, currency, and pay period must all be present and valid.
- Users can view and update only their own profile.

### Job Discovery

- Visitors and signed-in users can browse published jobs.
- Job listings show title, employer, location, employment type, and publication date.
- Users can filter published jobs by keyword, location, and employment type.
- A job detail page shows its full description, the employer's public display name, and any configured public company details.
- Draft and closed jobs are not exposed in public listings or to candidates as open opportunities.

Employer profiles and job postings are public read-only content. The application does not provide employer registration, employer profile editing, job management, or applicant review.

### Candidate Applications

- An authenticated candidate can apply to a published job that is not already closed.
- A candidate may submit an optional cover letter and expected compensation with an application. Compensation includes an amount, a three-letter ISO 4217 currency code, and a pay period (`HOUR`, `DAY`, `MONTH`, or `YEAR`).
- A candidate can view their own submitted applications and submission dates.
- A candidate cannot apply more than once to the same job.
- A candidate cannot modify or view another candidate's applications.
- Expected salary is specific to an application and is not stored as a candidate-wide preference.
- Employer-side application review and status updates are outside this product.
- Applications remain associated with their job and candidate if a job is later closed.

## Authorization and Data Protection

- Public access is limited to published job listings and their details, plus existing public authentication and static-resource routes.
- Application submission and candidate application history require the candidate role.
- Candidate profile, work history, address, and application routes require the candidate role and enforce ownership.
- Public job pages may show the seeded employer's display name, legal company name, description, website, industry, company size, and organization type.
- Validate ownership and role on the server for every read or mutation; hiding a UI control is not authorization.
- Validate all submitted fields and use CSRF protection for state-changing browser requests.
- Never expose passwords, private candidate profile data, or another candidate's application data.
- Administrative access must not silently bypass candidate record ownership checks.

## User Interface

- Reuse the existing Thymeleaf and CoreUI patterns.
- Replace the blank `/dashboard` scaffold view with the authenticated, role-appropriate landing page defined above; successful login must reach it using a normal page request.
- Provide candidate navigation for job search, applications, and profile editing.
- Show validation errors and success/failure feedback on forms.
- Provide empty states for no jobs, no applications, and incomplete candidate profiles.
- Keep core workflows usable on desktop and mobile.

## Acceptance Criteria

- An unauthenticated visitor can browse, filter, and view published jobs, but cannot apply.
- A candidate can apply once to a published job and can see that application in their own application list.
- A candidate can maintain work-experience records and see experience derived from their date ranges, with overlapping periods not double-counted.
- A candidate can provide a different optional expected compensation for each application.
- Application compensation is either entirely absent or contains a valid non-negative amount, ISO 4217 currency code, and supported pay period.
- A candidate cannot apply to a closed job or submit a duplicate application.
- Draft and closed jobs do not appear in public search results.
- A candidate can save and update the detailed profile fields and manage multiple addresses without another user accessing those records.
- Profile validation rejects invalid links, contact emails, and address ownership; an application cannot contain incomplete compensation; a profile cannot have more than one primary address.
- Employer profiles and job postings are read-only to visitors and candidates.
- Seed data includes at least 10 employer profiles and 40 job postings, with at least 30 published, 5 draft, and 5 closed postings.
- Invalid form input is rejected with useful validation feedback.
- Existing authentication and authorization behavior continues to work.
- Successful login opens a non-blank `/dashboard` appropriate to the authenticated role and does not display another candidate's private data.
- The application compiles and automated tests cover the primary workflows and authorization boundaries.

## Implementation Constraints

- Use the repository's existing Java/Spring/H2 stack.
- Do not add dependencies or external services unless required by the implementation and explicitly justified.
- Seed at least 10 public employer profiles and 40 job postings. Include at least 30 published, 5 draft, and 5 closed jobs, across multiple industries, employment types, and Philippine locations, including remote roles. Use deterministic fictional company and posting data.
- Keep the feature set limited to the requirements in this document; defer nice-to-haves.
