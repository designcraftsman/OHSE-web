-- Update employee names to fix the "Admin User" issue
-- Run this script in your database to update existing employee names

-- Update admin user
UPDATE employees 
SET first_name = 'Administrateur', last_name = 'Système' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'admin@example.com');

-- Update RH user
UPDATE employees 
SET first_name = 'Fatima', last_name = 'Alaoui' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'rh@example.com');

-- Update infirmier user
UPDATE employees 
SET first_name = 'Dr. Ahmed', last_name = 'Benali' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'infirmier@example.com');

-- Update medecin user
UPDATE employees 
SET first_name = 'Dr. Karim', last_name = 'Tazi' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'medecin@example.com');

-- Update HSE user
UPDATE employees 
SET first_name = 'Mohammed', last_name = 'El Fassi' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'hse@example.com');

-- Update salarie user
UPDATE employees 
SET first_name = 'Amina', last_name = 'Bouazza' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'salarie@example.com');

-- Update Badr's user
UPDATE employees 
SET first_name = 'Badr', last_name = 'Med' 
WHERE user_id IN (SELECT id FROM users WHERE email = 'battlehuma1@gmail.com');

-- Verify the changes
SELECT 
    u.email,
    e.first_name,
    e.last_name,
    CONCAT(e.first_name, ' ', e.last_name) as full_name
FROM users u
JOIN employees e ON u.id = e.user_id
WHERE u.email IN (
    'admin@example.com',
    'rh@example.com', 
    'infirmier@example.com',
    'medecin@example.com',
    'hse@example.com',
    'salarie@example.com',
    'battlehuma1@gmail.com'
)
ORDER BY u.email; 