-- Add missing columns to employees table
ALTER TABLE employees 
ADD COLUMN IF NOT EXISTS gender VARCHAR(20),
ADD COLUMN IF NOT EXISTS company VARCHAR(255),
ADD COLUMN IF NOT EXISTS dossier_number VARCHAR(100),
ADD COLUMN IF NOT EXISTS matricule_number VARCHAR(100);

-- Add comments to describe the new columns
COMMENT ON COLUMN employees.gender IS 'Sexe (Homme/Femme)';
COMMENT ON COLUMN employees.company IS 'Nom de l''entreprise';
COMMENT ON COLUMN employees.dossier_number IS 'Numéro de dossier';
COMMENT ON COLUMN employees.matricule_number IS 'Numéro de matricule';

-- Update existing records with default values if needed
UPDATE employees SET 
    gender = 'Non spécifié' WHERE gender IS NULL;
UPDATE employees SET 
    company = 'OHSE CAPITAL' WHERE company IS NULL;
UPDATE employees SET 
    dossier_number = 'OHSE-' || EXTRACT(YEAR FROM CURRENT_DATE) || LPAD(id::text, 4, '0') WHERE dossier_number IS NULL;
UPDATE employees SET 
    matricule_number = 'MAT-' || LPAD(id::text, 10, '0') WHERE matricule_number IS NULL;
