-- Default admin: admin@ticketmaster.local / Admin@12345 (BCrypt hash below)
INSERT INTO users (id, email, password_hash, full_name, role, status)
VALUES (
           gen_random_uuid(),
           'admin@ticketmaster.local',
           '$2a$10$XURPShQNCsLjp1ESc2laoObo9QZDhxz73hJPaEv7/cBha4pk0AgP.',
           'Platform Admin',
           'ADMIN',
           'ACTIVE'
       )
    ON CONFLICT (email) DO NOTHING;