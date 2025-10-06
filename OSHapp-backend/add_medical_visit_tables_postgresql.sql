-- Medical Visit Request System Database Migration (PostgreSQL)
-- This script creates the necessary tables for the medical visit request system

-- Create medical_visit_requests table
CREATE TABLE IF NOT EXISTS medical_visit_requests (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    motif VARCHAR(500) NOT NULL,
    date_souhaitee DATE NOT NULL,
    heure_souhaitee VARCHAR(10) NOT NULL,
    urgent BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    proposed_date DATE,
    proposed_time VARCHAR(10),
    confirmed_date DATE,
    confirmed_time VARCHAR(10),
    notes TEXT,
    assigned_nurse_id BIGINT,
    assigned_doctor_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_nurse_id) REFERENCES employees(id) ON DELETE SET NULL,
    FOREIGN KEY (assigned_doctor_id) REFERENCES employees(id) ON DELETE SET NULL
);

-- Create medical_visit_proposals table
CREATE TABLE IF NOT EXISTS medical_visit_proposals (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL,
    proposed_date DATE NOT NULL,
    proposed_time VARCHAR(10) NOT NULL,
    proposed_by VARCHAR(100) NOT NULL,
    reason TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    proposed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES medical_visit_requests(id) ON DELETE CASCADE
);

-- Add indexes for better performance
CREATE INDEX IF NOT EXISTS idx_medical_visit_employee_id ON medical_visit_requests(employee_id);
CREATE INDEX IF NOT EXISTS idx_medical_visit_status ON medical_visit_requests(status);
CREATE INDEX IF NOT EXISTS idx_medical_visit_urgent ON medical_visit_requests(urgent);
CREATE INDEX IF NOT EXISTS idx_medical_visit_created_at ON medical_visit_requests(created_at);
CREATE INDEX IF NOT EXISTS idx_medical_visit_assigned_medical_staff ON medical_visit_requests(assigned_nurse_id, assigned_doctor_id);
CREATE INDEX IF NOT EXISTS idx_medical_visit_employee_status ON medical_visit_requests(employee_id, status);
CREATE INDEX IF NOT EXISTS idx_medical_visit_date_range ON medical_visit_requests(date_souhaitee, proposed_date, confirmed_date);
CREATE INDEX IF NOT EXISTS idx_medical_visit_urgent_status ON medical_visit_requests(urgent, status);

CREATE INDEX IF NOT EXISTS idx_medical_visit_proposal_request_id ON medical_visit_proposals(request_id);
CREATE INDEX IF NOT EXISTS idx_medical_visit_proposal_status ON medical_visit_proposals(status);
CREATE INDEX IF NOT EXISTS idx_medical_visit_proposal_proposed_at ON medical_visit_proposals(proposed_at);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_medical_visit_requests_updated_at 
    BEFORE UPDATE ON medical_visit_requests 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Insert sample data for testing (optional)
-- Uncomment the following lines if you want to add sample data

/*
INSERT INTO medical_visit_requests (employee_id, motif, date_souhaitee, heure_souhaitee, urgent, status, notes) VALUES
(1, 'Contrôle médical annuel', '2024-02-15', '14:30', FALSE, 'PENDING', 'Visite de routine'),
(2, 'Douleur au dos', '2024-02-10', '09:00', TRUE, 'PROPOSED', 'Douleur persistante depuis 3 jours'),
(3, 'Consultation post-accident', '2024-02-12', '16:00', FALSE, 'CONFIRMED', 'Accident de travail mineur');

INSERT INTO medical_visit_proposals (request_id, proposed_date, proposed_time, proposed_by, reason, status) VALUES
(2, '2024-02-11', '10:00', 'Dr. Martin', 'Créneau plus adapté disponible', 'PENDING'),
(2, '2024-02-12', '14:00', 'Dr. Martin', 'Second créneau proposé', 'REJECTED');
*/ 