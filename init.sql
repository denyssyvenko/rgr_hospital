CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS department (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    beds_count INT NOT NULL CHECK (beds_count >= 0)
);

CREATE TABLE IF NOT EXISTS patient (
    id BIGSERIAL PRIMARY KEY,
    last_name VARCHAR(100) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    birth_date DATE,
    department_id BIGINT NOT NULL,
    FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS indicators (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    measured_at TIMESTAMP NOT NULL,
    temperature NUMERIC(4, 1),
    pressure VARCHAR(10),
    pulse INT,
    FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE CASCADE
);

-- Користувачі (паролі в Base64: admin -> YWRtaW4=, user -> dXNlcg==)
INSERT INTO users (login, password, role)
SELECT 'admin', 'YWRtaW4=', 'ADMIN'
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE login = 'admin');

INSERT INTO users (login, password, role)
SELECT 'user', 'dXNlcg==', 'USER'
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE login = 'user');

-- Відділення
INSERT INTO department (name, beds_count) VALUES
    ('Терапевтичне', 40),
    ('Хірургічне', 30),
    ('Кардіологічне', 25)
ON CONFLICT (name) DO NOTHING;

-- Хворі
INSERT INTO patient (last_name, first_name, birth_date, department_id)
SELECT 'Коваленко', 'Олена', DATE '1985-04-12', id FROM department WHERE name = 'Терапевтичне'
    AND NOT EXISTS (SELECT 1 FROM patient WHERE last_name = 'Коваленко');
INSERT INTO patient (last_name, first_name, birth_date, department_id)
SELECT 'Бондаренко', 'Іван', DATE '1972-11-03', id FROM department WHERE name = 'Терапевтичне'
    AND NOT EXISTS (SELECT 1 FROM patient WHERE last_name = 'Бондаренко');
INSERT INTO patient (last_name, first_name, birth_date, department_id)
SELECT 'Мельник', 'Андрій', DATE '1990-07-25', id FROM department WHERE name = 'Хірургічне'
    AND NOT EXISTS (SELECT 1 FROM patient WHERE last_name = 'Мельник');
INSERT INTO patient (last_name, first_name, birth_date, department_id)
SELECT 'Шевчук', 'Марія', DATE '1958-02-14', id FROM department WHERE name = 'Кардіологічне'
    AND NOT EXISTS (SELECT 1 FROM patient WHERE last_name = 'Шевчук');

-- Показники
INSERT INTO indicators (patient_id, measured_at, temperature, pressure, pulse)
SELECT p.id, v.measured_at, v.temperature, v.pressure, v.pulse
FROM patient p
JOIN (VALUES
    ('Коваленко', TIMESTAMP '2026-11-28 08:00', 37.8, '125/85', 88),
    ('Коваленко', TIMESTAMP '2026-11-29 08:00', 37.1, '120/80', 76),
    ('Бондаренко', TIMESTAMP '2026-11-29 09:30', 36.6, '140/90', 70),
    ('Мельник', TIMESTAMP '2026-11-29 10:15', 36.9, '118/76', 82),
    ('Шевчук', TIMESTAMP '2026-11-29 07:45', 36.5, '160/95', 94)
) AS v(last_name, measured_at, temperature, pressure, pulse) ON v.last_name = p.last_name
WHERE NOT EXISTS (SELECT 1 FROM indicators);
