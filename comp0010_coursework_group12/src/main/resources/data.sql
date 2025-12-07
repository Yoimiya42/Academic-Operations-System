--data.sql
--Those are for the initial data setup

-- 1. user_account
INSERT INTO user_account (username, password, role) VALUES
('Red',    'password', 'STUDENT'),
('White',  'password', 'STUDENT'),
('Black',  'password', 'STUDENT'),
('Yellow', 'password', 'STUDENT');

-- 2. student
INSERT INTO student (id, first_name, last_name, username, email, user_id) VALUES
(10001, 'Ruby',      'Rose',      'Red',    'ruby@outlook.com',
        (SELECT id FROM user_account WHERE username = 'Red')),
(10002, 'Weiss',     'Schnee',    'White',  'weiss@outlook.com',
        (SELECT id FROM user_account WHERE username = 'White')),
(10003, 'Blake',     'Belladona', 'Black',  'blake@outlook.com',
        (SELECT id FROM user_account WHERE username = 'Black')),
(10004, 'Xiaolong',  'Yang',      'Yellow', 'yang@outlook.com',
        (SELECT id FROM user_account WHERE username = 'Yellow'));

-- 3. module
INSERT INTO module (code, name, mnc, teacher_username) VALUES
('MODU0001', 'Software', FALSE, 'teacher1'),
('MODU0002', 'Hardware', FALSE, 'teacher2');

-- 4. registration
INSERT INTO registration (student_id, module_code, registration_data, status) VALUES
(10001, 'MODU0001', DATE '2025-01-01', 'REGISTERED'),
(10001, 'MODU0002', DATE '2025-01-01', 'REGISTERED'),

(10002, 'MODU0001', DATE '2025-01-01', 'REGISTERED'),
(10002, 'MODU0002', DATE '2025-01-01', 'REGISTERED'),

(10003, 'MODU0001', DATE '2025-01-01', 'REGISTERED'),
(10003, 'MODU0002', DATE '2025-01-01', 'REGISTERED'),

(10004, 'MODU0001', DATE '2025-01-01', 'REGISTERED'),
(10004, 'MODU0002', DATE '2025-01-01', 'REGISTERED');
