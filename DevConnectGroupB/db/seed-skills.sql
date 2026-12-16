-- Run against the devconnectB database after the application has created the skills table.
INSERT INTO skills (name, category) VALUES
    ('Java', 'Programming Language'),
    ('Spring Boot', 'Backend Framework'),
    ('PostgreSQL', 'Database'),
    ('JavaScript', 'Programming Language'),
    ('React', 'Frontend Framework'),
    ('Python', 'Programming Language'),
    ('Docker', 'DevOps'),
    ('AWS', 'Cloud'),
    ('Git', 'Developer Tools')
ON CONFLICT (name) DO NOTHING;
