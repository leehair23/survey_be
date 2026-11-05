-- 1. Insert Roles first (Foreign Key dependency)
INSERT INTO roles (name, description) VALUES 
('USER', 'Standard user'),
('ADMIN', 'Administrator')
ON CONFLICT (name) DO NOTHING; -- Safe to run multiple times

-- 2. Insert Admin User, using a subquery to get the correct role_id
INSERT INTO users (
    id, 
    username, 
    password, 
    email, 
    enabled, 
    role_id, 
    failed_login_attempts, 
    lock_time
)
VALUES (
    'd0660edf-5e93-418e-ab96-3c2624f4641c', -- Keep your existing UUID
    'admin',
    '$2a$12$vJ0EYVipzGF5kouAFL.HKuL13ayb3UeamNBwpCEUmOhjBR2UZs6E6', -- hash for 'admin@123'
    'admin@survey.com',
    TRUE,
    (SELECT id FROM roles WHERE name = 'ADMIN'), -- Dynamically fetch the ADMIN role ID
    0,
    NULL
)
ON CONFLICT (id) DO NOTHING;