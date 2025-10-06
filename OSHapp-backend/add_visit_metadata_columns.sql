-- Add new columns required by MedicalVisitRequest entity changes
-- Safe to run multiple times thanks to IF NOT EXISTS

ALTER TABLE medical_visit_requests
    ADD COLUMN IF NOT EXISTS visit_type varchar(50) NOT NULL DEFAULT 'SPONTANEE',
    ADD COLUMN IF NOT EXISTS due_date date,
    ADD COLUMN IF NOT EXISTS auto_generated boolean NOT NULL DEFAULT false,
    ADD COLUMN IF NOT EXISTS reprise_category varchar(64),
    ADD COLUMN IF NOT EXISTS reprise_details text;

-- Optional: backfill visit_type for existing rows that might be null (older PostgreSQL versions)
UPDATE medical_visit_requests SET visit_type = 'SPONTANEE' WHERE visit_type IS NULL;


