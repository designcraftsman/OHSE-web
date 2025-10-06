-- Check what employees exist in the database
-- This will help us understand the employee ID mapping

SELECT 
    e.id as employee_id,
    e.first_name,
    e.last_name,
    CONCAT(e.first_name, ' ', e.last_name) as full_name,
    e.department,
    u.email,
    u.username
FROM employees e
JOIN users u ON e.user_id = u.id
ORDER BY e.id;

-- Check specifically for Badr's user
SELECT 
    e.id as employee_id,
    e.first_name,
    e.last_name,
    CONCAT(e.first_name, ' ', e.last_name) as full_name,
    e.department,
    u.email,
    u.username
FROM employees e
JOIN users u ON e.user_id = u.id
WHERE u.email = 'battlehuma1@gmail.com' OR u.username LIKE '%badr%';

-- Check for admin user
SELECT 
    e.id as employee_id,
    e.first_name,
    e.last_name,
    CONCAT(e.first_name, ' ', e.last_name) as full_name,
    e.department,
    u.email,
    u.username
FROM employees e
JOIN users u ON e.user_id = u.id
WHERE u.email = 'admin@example.com' OR u.username = 'admin'; 