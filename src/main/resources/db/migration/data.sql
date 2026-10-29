-- BCrypt hash for 'admin@123' ($2a$12$, cost 12)
INSERT INTO users (id, username, password, email, enabled, role, failed_login_attempts, lock_time)
VALUES (
    'd0660edf-5e93-418e-ab96-3c2624f4641c',
    'admin',
    '$2a$12$vJ0EYVipzGF5kouAFL.HKuL13ayb3UeamNBwpCEUmOhjBR2UZs6E6',
    'admin@survey.com',
    TRUE,
    'ADMIN',
    0,
    NULL
)
ON CONFLICT (id) DO NOTHING;