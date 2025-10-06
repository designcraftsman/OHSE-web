-- Remove urgent column from medical_visit_requests table
-- This migration removes the urgent field that is no longer needed

-- Drop indexes that reference the urgent column
DROP INDEX IF EXISTS idx_medical_visit_urgent;
DROP INDEX IF EXISTS idx_medical_visit_urgent_status;

-- Remove the urgent column
ALTER TABLE medical_visit_requests DROP COLUMN IF EXISTS urgent;

-- Verify the column was removed
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'medical_visit_requests' 
AND column_name = 'urgent'; 