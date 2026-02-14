
-- Educational Institution Management System



DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS course_students;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS users;

-- TABLE: users

CREATE TABLE users (
                       id          BIGSERIAL PRIMARY KEY,
                       full_name   VARCHAR(100)        NOT NULL,
                       email       VARCHAR(100) UNIQUE NOT NULL,
                       password    VARCHAR(100)        NOT NULL,
                       role        VARCHAR(20)         NOT NULL CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT')),


                       student_id  VARCHAR(20),
                       year        INTEGER CHECK (year BETWEEN 1 AND 6),


    department  VARCHAR(100),


    admin_code  VARCHAR(50),

    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- TABLE: courses

CREATE TABLE courses (
                         id          BIGSERIAL PRIMARY KEY,
                         name        VARCHAR(100) NOT NULL,
                         description TEXT,
                         teacher_id  BIGINT REFERENCES users(id) ON DELETE SET NULL,

                         created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- TABLE: course_students

CREATE TABLE course_students (
                                 course_id   BIGINT REFERENCES courses(id) ON DELETE CASCADE,
                                 student_id  BIGINT REFERENCES users(id)   ON DELETE CASCADE,
                                 PRIMARY KEY (course_id, student_id)
);


-- TABLE: assignments

CREATE TABLE assignments (
                             id          BIGSERIAL PRIMARY KEY,
                             title       VARCHAR(100) NOT NULL,
                             type        VARCHAR(20)  NOT NULL CHECK (type IN ('MIDTERM', 'ENDTERM', 'FINAL')),
                             course_id   BIGINT       NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
                             weight      DECIMAL(3,2) NOT NULL CHECK (weight > 0 AND weight <= 1),

                             created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- TABLE: grades

CREATE TABLE grades (
                        id            BIGSERIAL PRIMARY KEY,
                        student_id    BIGINT         NOT NULL REFERENCES users(id)       ON DELETE CASCADE,
                        assignment_id BIGINT         NOT NULL REFERENCES assignments(id) ON DELETE CASCADE,
                        score         DECIMAL(5,2)   NOT NULL CHECK (score >= 0 AND score <= 100),

                        created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                        UNIQUE (student_id, assignment_id)
);


-- INDEXES for performance

CREATE INDEX idx_users_email    ON users(email);
CREATE INDEX idx_users_role     ON users(role);
CREATE INDEX idx_grades_student ON grades(student_id);
CREATE INDEX idx_assignments_course ON assignments(course_id);


-- SEED DATA — initial admin user

INSERT INTO users (full_name, email, password, role, admin_code)
VALUES ('System Administrator', 'admin@edu.com', 'admin123', 'ADMIN', 'ADM-001');

INSERT INTO users (full_name, email, password, role, department)
VALUES ('John Smith', 'teacher@edu.com', 'teacher123', 'TEACHER', 'Computer Science');

INSERT INTO users (full_name, email, password, role, student_id, year)
VALUES ('Alice Johnson', 'student@edu.com', 'student123', 'STUDENT', 'ST-001', 2);

INSERT INTO courses (name, description, teacher_id)
VALUES ('Java Programming', 'Core Java course with OOP principles', 2);

INSERT INTO course_students (course_id, student_id)
VALUES (1, 3);

INSERT INTO assignments (title, type, course_id, weight)
VALUES
    ('Midterm Exam',  'MIDTERM', 1, 0.30),
    ('Endterm Exam',  'ENDTERM', 1, 0.30),
    ('Final Project', 'FINAL',   1, 0.40);
