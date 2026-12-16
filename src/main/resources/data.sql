-- Job Board MVP deterministic seed data (see DATA-MODEL.md and PRD.md)

-- Roles
INSERT INTO roles (id, code, name, enabled) VALUES (1, 'ROLE_CANDIDATE', 'Candidate', TRUE);
INSERT INTO roles (id, code, name, enabled) VALUES (2, 'ROLE_ADMIN', 'Administrator', TRUE);
ALTER TABLE roles ALTER COLUMN id RESTART WITH 100;

-- Permissions
INSERT INTO permissions (id, code, name, path, enabled) VALUES (1, 'JOB_VIEW', 'View published jobs', '/jobs', TRUE);
INSERT INTO permissions (id, code, name, path, enabled) VALUES (2, 'APPLICATION_CREATE', 'Submit job applications', '/jobs/{id}/apply', TRUE);
INSERT INTO permissions (id, code, name, path, enabled) VALUES (3, 'APPLICATION_VIEW', 'View own applications', '/applications', TRUE);
INSERT INTO permissions (id, code, name, path, enabled) VALUES (4, 'PROFILE_MANAGE', 'Manage own candidate profile', '/profile', TRUE);
INSERT INTO permissions (id, code, name, path, enabled) VALUES (5, 'ADMIN_ACCESS', 'Administrator access', '/admin', TRUE);
ALTER TABLE permissions ALTER COLUMN id RESTART WITH 100;

-- Candidate role gets job-board permissions; admin role does not implicitly own candidate records.
INSERT INTO role_permissions (role_id, permission_id, enabled) VALUES (1, 1, TRUE);
INSERT INTO role_permissions (role_id, permission_id, enabled) VALUES (1, 2, TRUE);
INSERT INTO role_permissions (role_id, permission_id, enabled) VALUES (1, 3, TRUE);
INSERT INTO role_permissions (role_id, permission_id, enabled) VALUES (1, 4, TRUE);
INSERT INTO role_permissions (role_id, permission_id, enabled) VALUES (2, 5, TRUE);

-- Users (password for all seeded accounts: Password123!)
INSERT INTO users (id, username, password, enabled, created_at, updated_at) VALUES (1, 'admin', '$2a$10$KM2rYE7r2uIzG5spCbBpG.7tuZMZapDYmM8/JVbHUk/2KtxUo9sE6', TRUE, '2026-01-02 08:00:00', '2026-01-02 08:00:00');
INSERT INTO users (id, username, password, enabled, created_at, updated_at) VALUES (2, 'juan', '$2a$10$KM2rYE7r2uIzG5spCbBpG.7tuZMZapDYmM8/JVbHUk/2KtxUo9sE6', TRUE, '2026-01-03 08:00:00', '2026-01-03 08:00:00');
INSERT INTO users (id, username, password, enabled, created_at, updated_at) VALUES (3, 'maria', '$2a$10$KM2rYE7r2uIzG5spCbBpG.7tuZMZapDYmM8/JVbHUk/2KtxUo9sE6', TRUE, '2026-01-04 08:00:00', '2026-01-04 08:00:00');
ALTER TABLE users ALTER COLUMN id RESTART WITH 100;

INSERT INTO user_roles (user_id, role_id, enabled) VALUES (1, 2, TRUE);
INSERT INTO user_roles (user_id, role_id, enabled) VALUES (2, 1, TRUE);
INSERT INTO user_roles (user_id, role_id, enabled) VALUES (3, 1, TRUE);

-- Employer profiles (public read-only seeded content)
INSERT INTO employer_profiles (id, display_name, company_name, company_description, website_url, industry, company_size, organization_type, created_at, updated_at) VALUES
(1, 'Bahagi Financial Group', 'Bahagi Financial Group Incorporated', 'A universal bank serving Filipino families and small businesses with digital banking, lending, and treasury services.', 'https://bahagi.example.com', 'Banking and Financial Services', '1001+', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Lagoon Technologies', 'Lagoon Technologies Inc.', 'A software product company building payment, logistics, and retail platforms for Asian markets.', 'https://lagooontechnologies.example.com', 'Information Technology', '501-1000', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'MegaContact', 'MegaContact Business Process Services Corporation', 'A large BPO provider delivering customer experience, technical support, and back-office services from Cebu and Davao.', 'https://megacontact.example.com', 'Business Process Outsourcing', '1001+', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Perla Health', 'Perla Health Networks Inc.', 'A hospital network operating tertiary and primary care facilities across Metro Manila and the Visayas.', 'https://perlahealth.example.com', 'Healthcare', '501-1000', 'PUBLIC', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Himala Logistics', 'Himala Logistics Corporation', 'A freight forwarding and ground distribution company connecting manufacturers to nationwide retail networks.', 'https://himalalogistics.example.com', 'Logistics and Supply Chain', '201-500', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Daylight Energy', 'Daylight Energy Corporation', 'A power generation and distribution utility expanding renewable energy capacity across the Philippines.', 'https://daylightenergy.example.com', 'Energy and Utilities', '1001+', 'PUBLIC', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'Villa Ermita', 'Villa Ermita Hotels and Resorts Inc.', 'A hotel group operating city hotels and beach resorts in Metro Manila, Palawan, and Cebu.', 'https://villaermita.example.com', 'Hospitality and Tourism', '501-1000', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'Tindahan Online', 'Tindahan Online E-Commerce Inc.', 'The commerce team behind a leading Filipino online marketplace serving millions of sellers and buyers.', 'https://tindahanonline.example.com', 'E-Commerce and Retail', '201-500', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'Agos Media', 'Agos Media Group Corporation', 'A digital marketing and media production agency serving brand clients across Southeast Asia.', 'https://agosmedia.example.com', 'Marketing and Media', '51-200', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'Palay Prime', 'Palay Prime Agriculture Cooperative', 'A farmer-owned cooperative aggregating supply, logistics, and fair-trade markets for rice farming communities.', 'https://palayprime.example.com', 'Agriculture', '11-50', 'OTHER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'Summit Telecom', 'Summit Telecom Philippines Inc.', 'A nationwide telecommunications provider offering broadband, mobile, and enterprise fiber services.', 'https://summittelecom.example.com', 'Telecommunications', '1001+', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'Bituin Games', 'Bituin Gaming Studios Corporation', 'A mobile game studio developing casual and mid-core titles for global audiences.', 'https://bituingames.example.com', 'Gaming and Interactive Media', '51-200', 'PRIVATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE employer_profiles ALTER COLUMN id RESTART WITH 100;

-- Jobs: ids 1-32 PUBLISHED, 33-38 DRAFT, 39-45 CLOSED
INSERT INTO jobs (id, employer_profile_id, title, description, location, employment_type, status, published_at, created_at, updated_at) VALUES
(1, 2, 'Senior Java Developer', 'Design and build backend services for our digital payments platform. You will own APIs end to end, mentor engineers, and improve system reliability.', 'Taguig', 'FULL_TIME', 'PUBLISHED', '2026-02-02 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 'Frontend Engineer (React)', 'Build responsive merchant dashboards used by thousands of online sellers. Work closely with designers and product managers in a remote-first team.', 'Remote (Philippines)', 'FULL_TIME', 'PUBLISHED', '2026-02-09 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 2, 'QA Automation Engineer', 'Expand our automated test coverage for payment flows using modern tooling. Collaborate with developers to shift quality left.', 'Taguig', 'CONTRACT', 'PUBLISHED', '2026-03-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 1, 'Branch Bank Teller', 'Serve walk-in customers with deposits, withdrawals, and account inquiries while upholding bank service standards.', 'Makati', 'FULL_TIME', 'PUBLISHED', '2026-02-05 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 1, 'Risk Analyst', 'Assess credit and operational risk for small business loans. Prepare reports for the credit committee and monitor portfolio health.', 'Makati', 'FULL_TIME', 'PUBLISHED', '2026-03-10 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 1, 'Digital Banking Support Specialist', 'Help customers with the mobile banking app through chat and phone channels. Night shift differential applies.', 'Quezon City', 'PART_TIME', 'PUBLISHED', '2026-04-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 3, 'Customer Service Representative', 'Handle inbound voice accounts for a global telecom client. HMO benefits and allowances included; nightly shift.', 'Cebu', 'FULL_TIME', 'PUBLISHED', '2026-02-12 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 3, 'Technical Support Advocate (Night Shift)', 'Troubleshoot internet and software issues for enterprise clients over voice and chat. Broadband experience is a plus.', 'Davao', 'FULL_TIME', 'PUBLISHED', '2026-03-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 3, 'Workforce Operations Trainee', 'A six-month paid training program for fresh graduates entering BPO operations. Includes certification and possible hire.', 'Cebu', 'TEMPORARY', 'PUBLISHED', '2026-05-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 4, 'Staff Nurse (ICU)', 'Provide critical care to patients in our tertiary hospital unit. Requires PRC license and one year of ICU experience.', 'Quezon City', 'FULL_TIME', 'PUBLISHED', '2026-02-20 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 4, 'Medical Technologist', 'Run clinical diagnostics in a accredited laboratory. Licensing required; weekend rotation applies.', 'Makati', 'FULL_TIME', 'PUBLISHED', '2026-04-10 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 4, 'Hospital Administrative Assistant', 'Support patient admissions, records, and billing queries at our outpatient department.', 'Paranaque', 'FULL_TIME', 'PUBLISHED', '2026-05-20 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 5, 'Logistics Coordinator', 'Coordinate daily freight movements and resolve delivery exceptions with drivers and clients.', 'Tarlac', 'FULL_TIME', 'PUBLISHED', '2026-03-05 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 5, 'Delivery Truck Driver', 'Operate a 4-ton delivery truck for intra-city retail distribution routes. Non-professional driver license required.', 'General Trias', 'FULL_TIME', 'PUBLISHED', '2026-03-20 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(15, 5, 'Warehouse Encoder', 'Encode inbound and outbound inventory records with accuracy targets. Flexible weekend schedule available.', 'Santa Rosa', 'PART_TIME', 'PUBLISHED', '2026-06-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(16, 6, 'Electrical Engineer (Power Distribution)', 'Supervise distribution network maintenance and outage restoration across a designated area.', 'Quezon City', 'FULL_TIME', 'PUBLISHED', '2026-04-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(17, 6, 'Renewable Energy Project Intern', 'Assist the projects team with solar site assessments and documentation. For graduating engineering students.', 'Baguio', 'TEMPORARY', 'PUBLISHED', '2026-06-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(18, 7, 'Hotel Front Desk Agent', 'Check in guests and coordinate requests at our Palawan beach resort. Basic conversational Japanese is a plus.', 'El Nido', 'FULL_TIME', 'PUBLISHED', '2026-02-25 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(19, 7, 'Guest Relations Associate', 'Handle guest feedback and special requests at our Makati city hotel front office.', 'Makati', 'FULL_TIME', 'PUBLISHED', '2026-05-05 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(20, 8, 'E-Commerce Operations Specialist', 'Monitor marketplace seller performance and resolve operational escalations during peak season.', 'Pasig', 'FULL_TIME', 'PUBLISHED', '2026-03-25 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(21, 8, 'Retail Merchandiser (Weekend)', 'Set up product displays and stock levels in partner supermarkets across Metro Manila. Weekend-only schedule.', 'Quezon City', 'PART_TIME', 'PUBLISHED', '2026-06-10 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(22, 8, 'Graphic Designer', 'Create promotional assets and social creatives for marketplace campaigns. Portfolio required.', 'Remote (Philippines)', 'CONTRACT', 'PUBLISHED', '2026-07-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(23, 9, 'Social Media Executive', 'Plan and run social campaigns for brand clients including content calendars and community management.', 'Mandaluyong', 'FULL_TIME', 'PUBLISHED', '2026-04-05 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(24, 9, 'Video Editor', 'Edit short-form video content for clients across TikTok and YouTube. Adobe Suite proficiency required.', 'Remote (Philippines)', 'CONTRACT', 'PUBLISHED', '2026-07-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(25, 10, 'Farm Operations Assistant', 'Support daily cooperative farm operations including planting schedules and member training.', 'Cabanatuan', 'TEMPORARY', 'PUBLISHED', '2026-08-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(26, 10, 'Agricultural Supply Chain Clerk', 'Coordinate aggregation and hauling of member harvests with our logistics partners.', 'Iloilo', 'FULL_TIME', 'PUBLISHED', '2026-08-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(27, 11, 'Network Planning Engineer', 'Analyze traffic and plan fiber network capacity upgrades for the Metro Manila region.', 'Pasig', 'FULL_TIME', 'PUBLISHED', '2026-04-25 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(28, 11, 'Call Center Agent (Broadband)', 'Handle inbound broadband support and sales retention calls. Complete training provided.', 'Bacolod', 'FULL_TIME', 'PUBLISHED', '2026-05-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(29, 11, 'Fiber Technician', 'Install and repair fiber-to-the-home connections following safety standards. Company tooling provided.', 'Davao', 'CONTRACT', 'PUBLISHED', '2026-07-20 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(30, 12, 'Game Artist (2D)', 'Produce character and environment art for our casual mobile titles. Stylized 2D portfolio required.', 'Remote (Philippines)', 'CONTRACT', 'PUBLISHED', '2026-06-20 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(31, 12, 'Community Manager', 'Grow and engage our player communities across Discord and social platforms. Game experience preferred.', 'Remote (Philippines)', 'PART_TIME', 'PUBLISHED', '2026-09-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(32, 4, 'Pharmacy Assistant', 'Support licensed pharmacists in dispensing and inventory at our outpatient pharmacy.', 'Iloilo', 'FULL_TIME', 'PUBLISHED', '2026-09-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(33, 1, 'Treasury Analyst', 'Monitor liquidity positions and support FX trading operations for the corporate book.', 'Makati', 'FULL_TIME', 'DRAFT', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(34, 2, 'DevOps Engineer', 'Own our CI/CD pipelines and cloud infrastructure across multi-region deployments.', 'Taguig', 'FULL_TIME', 'DRAFT', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(35, 3, 'Quality Auditor', 'Audit voice and chat accounts for compliance with client quality standards.', 'Cebu', 'FULL_TIME', 'DRAFT', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(36, 6, 'Safety Officer', 'Enforce site safety protocols across generation facilities in the northern grid.', 'Baguio', 'FULL_TIME', 'DRAFT', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(37, 8, 'Data Analyst', 'Build dashboards and experiments analysis for marketplace growth teams.', 'Pasig', 'CONTRACT', 'DRAFT', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(38, 12, 'QA Tester (Mobile Games)', 'Execute test plans on new game builds across Android device farms.', 'Remote (Philippines)', 'FULL_TIME', 'DRAFT', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(39, 1, 'Loan Officer', 'Source and process small business loan applications within assigned territory.', 'Makati', 'FULL_TIME', 'CLOSED', '2026-01-15 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(40, 2, 'Backend Developer (Go)', 'Built internal microservices in Go for our logistics platform. Position filled.', 'Taguig', 'CONTRACT', 'CLOSED', '2026-01-20 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(41, 3, 'Bilingual CSR (Japanese)', 'Handled voice accounts for a Japanese retail client. Position filled.', 'Cebu', 'FULL_TIME', 'CLOSED', '2026-02-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(42, 4, 'Physical Therapist', 'Delivered rehabilitation programs for post-surgical patients. Position filled.', 'Quezon City', 'FULL_TIME', 'CLOSED', '2026-02-10 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(43, 5, 'Fleet Dispatcher', 'Scheduled daily truck departures and tracked deliveries nationwide. Position filled.', 'Tarlac', 'FULL_TIME', 'CLOSED', '2026-03-01 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(44, 7, 'Housekeeping Supervisor', 'Led housekeeping teams across two resort properties. Position filled.', 'Paranaque', 'FULL_TIME', 'CLOSED', '2026-03-12 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(45, 11, 'Billing Specialist', 'Processed subscriber billing adjustments and reconciliations. Position filled.', 'Pasig', 'PART_TIME', 'CLOSED', '2026-04-02 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE jobs ALTER COLUMN id RESTART WITH 100;

-- Candidate profiles for seeded candidate accounts
INSERT INTO candidate_profiles (id, user_id, first_name, middle_name, last_name, preferred_name, contact_email, phone_number, professional_headline, professional_summary, linkedin_url, portfolio_url, desired_employment_type, preferred_workplace_type, created_at, updated_at) VALUES
(1, 2, 'Juan', 'Santos', 'Dela Cruz', 'Juan', 'juan.delacruz@example.com', '+63 917 555 0101', 'Software engineer focused on backend platforms', 'Junior software developer with four years of experience building web services and customer-facing tools. Looking to grow into a senior engineering role.', 'https://www.linkedin.com/in/juan-delacruz-example', 'https://juandelacruz.example.com', 'FULL_TIME', 'HYBRID', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 3, 'Maria', 'Reyes', 'Santos', 'Mari', 'maria.santos@example.com', '+63 918 555 0102', 'Registered nurse with critical care experience', 'ICU staff nurse seeking hospital or community health roles within Metro Manila.', NULL, NULL, 'FULL_TIME', 'ONSITE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE candidate_profiles ALTER COLUMN id RESTART WITH 100;

-- Work history for seeded candidates
INSERT INTO work_experiences (id, candidate_profile_id, employer_name, job_title, start_date, end_date, description, created_at, updated_at) VALUES
(1, 1, 'MegaContact Business Process Services Corporation', 'Customer Support Associate', '2019-03-01', '2021-06-30', 'Supported telecom accounts across voice and chat channels; promoted to team lead in 2020.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 1, 'Lagoon Technologies Inc.', 'Junior Software Developer', '2021-08-01', NULL, 'Maintain internal payment reconciliation services and build React admin tooling.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 2, 'Perla Health Networks Inc.', 'Staff Nurse (ICU)', '2022-02-01', '2024-12-31', 'Provided critical care in a 20-bed ICU unit and mentored student nurses.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE work_experiences ALTER COLUMN id RESTART WITH 100;

-- Private candidate addresses
INSERT INTO candidate_addresses (id, candidate_profile_id, address_type, label, address_line_1, address_line_2, locality, administrative_area, postal_code, country_code, is_primary, created_at, updated_at) VALUES
(1, 1, 'HOME', 'Home', 'Unit 5B Rizal Residences, 12 Mabini Street', 'Barangay Poblacion', 'Makati', 'Metro Manila', '1200', 'PH', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 1, 'MAILING', 'PO Box', 'PO Box 2231 GCQ', NULL, 'Makati City', 'Metro Manila', '1299', 'PH', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 2, 'HOME', 'Home', '34 Lakandula Street', 'Brgy. Batasan Hills', 'Quezon City', 'Metro Manila', '1126', 'PH', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE candidate_addresses ALTER COLUMN id RESTART WITH 100;

-- Sample applications from seeded candidate juan (profile 1)
INSERT INTO applications (id, candidate_profile_id, job_id, cover_letter, expected_salary_amount, expected_salary_currency, expected_salary_period, status, submitted_at, updated_at) VALUES
(1, 1, 1, 'I have shipped payment-adjacent services for three years and would love to grow with your platform team.', 85000.00, 'PHP', 'MONTH', 'SUBMITTED', '2026-11-20 10:00:00', '2026-11-20 10:00:00'),
(2, 1, 7, NULL, NULL, NULL, NULL, 'SUBMITTED', '2026-11-25 14:30:00', '2026-11-25 14:30:00');
ALTER TABLE applications ALTER COLUMN id RESTART WITH 100;