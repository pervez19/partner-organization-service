-- partner-organization-service: dummy data for local testing. NOT for production.
-- Run after 2026-12-18_partner-organization-schema.sql:
--   psql -U postgres -d db-partner-organization -f 2026-12-18_partner-organization-dummy-data.sql
--
-- Before running, set these three values (in the DO block below) to a real user of db-acl,
-- otherwise the API (which filters by the token's account id) shows none of these rows:
--   v_account  = account_details.account_id of your account
--   v_user_id  = users.id of the user who "created" the rows
--   v_email    = that user's email
-- WARNING: it first empties ALL four tables (every account), so it can be run again and again.

BEGIN;

-- start clean: removes the data of every account. Sequences are not reset (ids keep growing), which is harmless.
TRUNCATE TABLE audit_logs, partner_projects, projects, partners;

DO $$
DECLARE
    v_account TEXT   := '1795014771224877048';   -- account_details.account_id
    v_user_id BIGINT := 2;                       -- users.id
    v_email   TEXT   := 'pervezdiu16@gmail.com'; -- users.email
    v_now     BIGINT := (extract(epoch FROM now()) * 1000)::BIGINT;
    v_day     BIGINT := 86400000;
    -- highest ids before this script: sequence ids only grow, so the rows inserted below have bigger ids
    v_partner_from    BIGINT := (SELECT coalesce(max(id), 0) FROM partners);
    v_project_from    BIGINT := (SELECT coalesce(max(id), 0) FROM projects);
    v_assignment_from BIGINT := (SELECT coalesce(max(id), 0) FROM partner_projects);
BEGIN
    -- ----------------------------------------------------------------------------------------
    -- partners (ids from the sequence, so Hibernate's later ids never collide)
    -- ----------------------------------------------------------------------------------------
    INSERT INTO partners (id, uuid, account_id, organization_name, organization_code, organization_type, description,
                          contact_person, email, phone, address, country, website, status,
                          created_by, created_at, updated_by, updated_at)
    SELECT nextval('partners_seq'), replace(gen_random_uuid()::text, '-', ''), v_account,
           p.name, p.code, p.type, p.description, p.contact, p.email, p.phone, p.address, p.country, p.website, p.status,
           v_email, v_now - p.age * v_day, v_email, v_now - p.age * v_day
    FROM (VALUES
        ('BRAC',                         'BRAC',   'NGO',           'Development organisation working on poverty alleviation', 'Rahim Uddin',   'contact@brac.example',     '+8801711000001', 'Mohakhali, Dhaka',     'Bangladesh',     'https://brac.example',     'ACTIVE',    90),
        ('Ministry of Health',           'MOH',    'GOVERNMENT',    'Government health ministry',                               'Karim Ahmed',   'info@moh.example',         '+8801711000002', 'Secretariat, Dhaka',   'Bangladesh',     'https://moh.example',      'ACTIVE',    85),
        ('Grameen Solutions Ltd',        'GSL',    'PRIVATE',       'Technology partner for field data collection',             'Nusrat Jahan',  'hello@gsl.example',        '+8801711000003', 'Gulshan, Dhaka',       'Bangladesh',     'https://gsl.example',      'ACTIVE',    70),
        ('University of Dhaka',          'DU',     'ACADEMIC',      'Research and evaluation partner',                          'Dr. Hasan',     'research@du.example',      '+8801711000004', 'Nilkhet, Dhaka',       'Bangladesh',     'https://du.example',       'ACTIVE',    60),
        ('UNICEF Bangladesh',            'UNICEF', 'INTERNATIONAL', 'Child health and education programmes',                    'Sarah Collins', 'dhaka@unicef.example',     '+8801711000005', 'Agargaon, Dhaka',      'Bangladesh',     'https://unicef.example',   'ACTIVE',    55),
        ('Global Health Fund',           'GHF',    'DONOR',         'Funds maternal and child health projects',                 'John Miller',   'grants@ghf.example',       '+41220000006',   'Geneva',               'Switzerland',    'https://ghf.example',      'ACTIVE',    50),
        ('Save Our Rivers',              'SOR',    'NGO',           'Water and sanitation NGO',                                 'Tania Akter',   'info@sor.example',         '+8801711000007', 'Sylhet',               'Bangladesh',     NULL,                       'INACTIVE',  40),
        ('Asia Climate Network',         'ACN',    'INTERNATIONAL', 'Regional climate resilience network',                      'Ken Tanaka',    'office@acn.example',       '+6620000008',    'Bangkok',              'Thailand',       'https://acn.example',      'ACTIVE',    30),
        ('Rural Microfinance Trust',     'RMT',    'NGO',           'Microcredit for rural women',                              'Farhana Islam', 'contact@rmt.example',      '+8801711000009', 'Rajshahi',             'Bangladesh',     NULL,                       'SUSPENDED', 20),
        ('Community Volunteers Group',   'CVG',    'OTHER',         'Local volunteer network',                                  'Sabbir Hossain', NULL,                      '+8801711000010', 'Khulna',               'Bangladesh',     NULL,                       'ACTIVE',    10)
    ) AS p(name, code, type, description, contact, email, phone, address, country, website, status, age);

    -- ----------------------------------------------------------------------------------------
    -- projects
    -- ----------------------------------------------------------------------------------------
    INSERT INTO projects (id, uuid, account_id, project_name, project_code, description, start_date, end_date, status,
                          budget, funding_source, location, created_by, created_at, updated_by, updated_at)
    SELECT nextval('projects_seq'), replace(gen_random_uuid()::text, '-', ''), v_account,
           p.name, p.code, p.description, p.start_date::DATE, p.end_date::DATE, p.status,
           p.budget, p.funding, p.location,
           v_email, v_now - p.age * v_day, v_email, v_now - p.age * v_day
    FROM (VALUES
        ('Maternal Health Improvement',   'MHI-2025', 'Better antenatal care in rural clinics',     '2025-01-01', '2026-12-31', 'ONGOING',   2500000.00, 'Global Health Fund', 'Sylhet',     80),
        ('Clean Water for Schools',       'CWS-2025', 'Tube wells and sanitation in 200 schools',   '2025-03-15', '2026-06-30', 'ONGOING',   1200000.00, 'UNICEF',             'Khulna',     75),
        ('Digital Health Records',        'DHR-2026', 'Electronic patient records for clinics',     '2026-02-01', NULL,         'PLANNED',    800000.00, 'Ministry of Health', 'Dhaka',      65),
        ('Flood Resilience Programme',    'FRP-2024', 'Raised homesteads and early warning',        '2024-06-01', '2025-12-31', 'COMPLETED', 3100000.00, 'Asia Climate Network','Sirajganj', 60),
        ('Women Entrepreneurs Fund',      'WEF-2025', 'Seed grants and training for women',         '2025-07-01', '2027-06-30', 'ON_HOLD',    450000.00, 'Rural Microfinance Trust','Rajshahi', 45),
        ('Child Nutrition Survey',        'CNS-2025', 'Nationwide nutrition baseline survey',       '2025-09-01', '2026-03-31', 'ONGOING',    300000.00, 'UNICEF',             'Nationwide', 35),
        ('School Meal Pilot',             'SMP-2024', 'Pilot of daily school meals',                '2024-01-10', '2024-12-20', 'CANCELLED',  150000.00, NULL,                 'Barishal',   25),
        ('Climate Smart Agriculture',     'CSA-2026', 'Salt-tolerant crops for coastal farmers',    '2026-04-01', '2028-03-31', 'PLANNED',   1750000.00, 'Global Health Fund', 'Satkhira',   5)
    ) AS p(name, code, description, start_date, end_date, status, budget, funding, location, age);

    -- ----------------------------------------------------------------------------------------
    -- partner_projects (looked up by code, so it works whatever ids the sequences gave)
    -- ----------------------------------------------------------------------------------------
    INSERT INTO partner_projects (id, uuid, account_id, partner_id, project_id, relationship_type, assigned_date, remarks,
                                  status, created_by, created_at, updated_by, updated_at)
    SELECT nextval('partner_projects_seq'), replace(gen_random_uuid()::text, '-', ''), v_account,
           pa.id, pr.id, a.type, a.assigned::DATE, a.remarks, a.status,
           v_email, v_now - a.age * v_day, v_email, v_now - a.age * v_day
    FROM (VALUES
        ('GHF',    'MHI-2025', 'FUNDING_PARTNER',       '2025-01-01', 'Main donor',                    'ACTIVE',  80),
        ('BRAC',   'MHI-2025', 'LEAD_PARTNER',          '2025-01-05', 'Runs the clinics',              'ACTIVE',  79),
        ('MOH',    'MHI-2025', 'COLLABORATING_PARTNER', '2025-01-10', NULL,                            'ACTIVE',  78),
        ('UNICEF', 'CWS-2025', 'FUNDING_PARTNER',       '2025-03-15', NULL,                            'ACTIVE',  74),
        ('SOR',    'CWS-2025', 'IMPLEMENTING_PARTNER',  '2025-03-20', 'Replaced by BRAC in phase 2',   'REMOVED', 73),
        ('BRAC',   'CWS-2025', 'IMPLEMENTING_PARTNER',  '2025-09-01', 'Phase 2',                       'ACTIVE',  50),
        ('MOH',    'DHR-2026', 'LEAD_PARTNER',          '2026-01-15', NULL,                            'ACTIVE',  64),
        ('GSL',    'DHR-2026', 'IMPLEMENTING_PARTNER',  '2026-01-20', 'Software vendor',               'ACTIVE',  63),
        ('ACN',    'FRP-2024', 'LEAD_PARTNER',          '2024-06-01', NULL,                            'ACTIVE',  59),
        ('CVG',    'FRP-2024', 'COLLABORATING_PARTNER', '2024-07-01', 'Community mobilisation',        'ACTIVE',  58),
        ('RMT',    'WEF-2025', 'LEAD_PARTNER',          '2025-07-01', 'On hold while partner is suspended', 'ACTIVE', 44),
        ('DU',     'CNS-2025', 'LEAD_PARTNER',          '2025-09-01', 'Survey design and analysis',    'ACTIVE',  34),
        ('UNICEF', 'CNS-2025', 'FUNDING_PARTNER',       '2025-09-01', NULL,                            'ACTIVE',  34),
        ('BRAC',   'SMP-2024', 'IMPLEMENTING_PARTNER',  '2024-01-10', 'Project cancelled',             'REMOVED', 24),
        ('ACN',    'CSA-2026', 'COLLABORATING_PARTNER', '2026-03-01', NULL,                            'ACTIVE',   4),
        ('DU',     'CSA-2026', 'COLLABORATING_PARTNER', '2026-03-05', 'Crop trials',                   'ACTIVE',   3)
    ) AS a(partner_code, project_code, type, assigned, remarks, status, age)
    JOIN partners pa ON pa.account_id = v_account AND pa.organization_code = a.partner_code AND NOT pa.is_deleted
    JOIN projects pr ON pr.account_id = v_account AND pr.project_code  = a.project_code AND NOT pr.is_deleted;

    -- ----------------------------------------------------------------------------------------
    -- audit_logs: one CREATE / ASSIGN entry per row above, one UNASSIGN per removed assignment.
    -- id > ..._from: only the rows inserted by this script, not rows the account already had.
    -- ----------------------------------------------------------------------------------------
    INSERT INTO audit_logs (id, account_id, entity_type, entity_id, action, old_values, new_values,
                            performed_by_id, performed_by, performed_at)
    SELECT nextval('audit_logs_seq'), v_account, x.entity_type, x.entity_id, x.action, NULL, x.new_values,
           v_user_id, v_email, x.at
    FROM (
        SELECT 'PARTNER' AS entity_type, id AS entity_id, 'CREATE' AS action, created_at AS at,
               json_build_object('organizationName', organization_name, 'organizationCode', organization_code,
                                 'status', status)::text AS new_values
        FROM partners WHERE account_id = v_account AND id > v_partner_from
        UNION ALL
        SELECT 'PROJECT', id, 'CREATE', created_at,
               json_build_object('projectName', project_name, 'projectCode', project_code, 'status', status)::text
        FROM projects WHERE account_id = v_account AND id > v_project_from
        UNION ALL
        SELECT 'PARTNER_PROJECT', id, 'ASSIGN', created_at,
               json_build_object('partnerId', partner_id, 'projectId', project_id,
                                 'relationshipType', relationship_type)::text
        FROM partner_projects WHERE account_id = v_account AND id > v_assignment_from
        UNION ALL
        SELECT 'PARTNER_PROJECT', id, 'UNASSIGN', created_at + v_day,
               json_build_object('status', status)::text
        FROM partner_projects WHERE account_id = v_account AND id > v_assignment_from AND status = 'REMOVED'
    ) x
    ORDER BY x.at;
END $$;

COMMIT;
