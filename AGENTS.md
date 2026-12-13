# AGENTS.md

## Project

- Implement the job-board MVP in [PRD.md](PRD.md), using [DATA-MODEL.md](DATA-MODEL.md) as the domain model.
- Java 21 Spring Boot 4.1.1 Maven project.
- Package: `com.allensandiego.ai`; main class: `AiApplication`.
- Stack: Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, Bean Validation, Lombok, H2, and CoreUI.
- UI assets and Thymeleaf templates live under `src/main/resources`.
- The existing application is an authentication and administration scaffold. Do not assume job-board workflows are already implemented.
- `schema.sql` and `data.sql` intentionally contain only starter comments. Define the schema, constraints, and deterministic seed data from the PRD and data model; do not restore or assume earlier SQL contents.

## Product Scope

- Visitors can browse and search published jobs. Candidates manage their own profiles, apply once per job, and view their own applications.
- Employer profiles and job postings are public, read-only seeded content. Do not implement employer registration, employer login, job management, or applicant review.
- Reuse the existing authentication scaffold and implement the user, role, and permission model described in the data model. Candidate accounts use the candidate role; retain administrator support without implicitly bypassing candidate record ownership.
- Candidate profiles contain personal/professional details and preferences. Work history is stored in separate records; derive total experience from merged date intervals rather than storing a years-experience value.
- Candidate addresses are private child records of candidate profiles.
- Employer profiles contain public company information only and have no login account, private contacts, or address records.
- Expected compensation belongs to an individual application. If supplied, its amount, ISO 4217 currency, and pay period must all be present.
- Replace the scaffold's blank `/dashboard` with the candidate/admin authenticated landing page in the PRD; successful login must reach it through a normal page request.
- Keep the implementation within the PRD's MVP and non-goals; do not add LLM features, resume uploads, external services, or commercial job-board functionality unless requirements change.

## Security

See `src/main/java/com/allensandiego/ai/config/SecurityConfig.java` for current behavior.

- Current public routes include static resources, `/h2-console/**`, `/authentication/login`, `/authentication/register`, and `/error`; other requests require authentication.
- The product requires published job browse/search/detail routes and public employer profiles to be public. Update security rules accordingly; keep draft jobs, applications, and candidate profile data protected as specified in the PRD.
- Require the candidate role for applying and viewing one's applications. Enforce ownership for all candidate profiles, addresses, work history, and applications.
- Check ownership server-side even when a URL, form field, or submitted identifier identifies a record.
- Keep CSRF protection enabled for state-changing browser requests. H2 frames require `sameOrigin` frame options.
- Do not expose private profile details or addresses on public pages.

## Existing Routes

- `AuthenticationController` serves `/authentication/login` and `/authentication/register`; registration redirects to login.
- `HomeController` currently maps `/` to `index` and `/dashboard` to `blank`; replace the blank dashboard with the candidate/admin page required by the PRD.
- Successful login is configured to reach `/dashboard`; ensure the result is a normal page request and renders the authenticated candidate's or administrator's dashboard.
- Follow existing controller and Thymeleaf patterns when adding the PRD's workflows; no job-board route contract exists yet.

## Database

- H2 in-memory database is configured in `src/main/resources/application.properties`.
- SQL initialization and JPA settings are also in `application.properties`.
- `src/main/resources/schema.sql` and `src/main/resources/data.sql` are intentionally template-only. Implement them from [DATA-MODEL.md](DATA-MODEL.md) and the PRD as part of the requested product work.
- Use one shared account model; do not create duplicate account tables. Employer profiles are public company records and must not reference login accounts.
- Keep schema, seed roles, entity relationships, and authorization behavior consistent with [DATA-MODEL.md](DATA-MODEL.md).

## Commands

- Build: `mvn compile`
- Test: `mvn test`
- Package: `mvn package`
- Run: `mvn spring-boot:run`

## Tests

- JUnit 5 tests are in `src/test/java/com/allensandiego/ai`.
- Spring integration and Playwright browser tests use a random local port.
- Run focused tests with `mvn -Dtest=AiApplicationTests test`.
- Cover the PRD's core workflows and authorization boundaries, including the candidate/admin dashboard, candidate ownership, duplicate applications, job visibility by status, private profile data, and compensation validation.
- Verify seeded data includes the minimum number and status mix of employer profiles and job postings required by the PRD.
- Add or update Playwright screenshots under `target/screenshots/` only when visual assertions require them.
