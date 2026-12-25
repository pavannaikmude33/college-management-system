-- College Management System — MySQL schema (14 tables)
-- Usage: mysql -u root -p < database/schema.sql
-- The Spring Boot app also creates/updates tables via JPA (ddl-auto=update);
-- this script is the reference DDL and can be used to pre-create the database.
CREATE DATABASE IF NOT EXISTS college_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE college_management;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(60) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  full_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE,
  role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','FACULTY','STUDENT')),
  enabled BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS departments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  code VARCHAR(20) NOT NULL UNIQUE,
  description VARCHAR(500)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS courses (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  code VARCHAR(20) NOT NULL UNIQUE,
  duration_years INT NOT NULL,
  total_semesters INT NOT NULL,
  department_id BIGINT NOT NULL,
  CONSTRAINT fk_course_department FOREIGN KEY (department_id) REFERENCES departments(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS students (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  roll_number VARCHAR(30) NOT NULL UNIQUE,
  first_name VARCHAR(255) NOT NULL,
  last_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE,
  phone VARCHAR(255), address VARCHAR(500), gender VARCHAR(20),
  date_of_birth DATE, admission_date DATE,
  semester INT NOT NULL, status VARCHAR(20),
  user_id BIGINT UNIQUE,
  department_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_student_department FOREIGN KEY (department_id) REFERENCES departments(id),
  CONSTRAINT fk_student_course FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS faculty (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_id VARCHAR(30) NOT NULL UNIQUE,
  first_name VARCHAR(255) NOT NULL,
  last_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE,
  phone VARCHAR(255), designation VARCHAR(255), qualification VARCHAR(255),
  joining_date DATE,
  user_id BIGINT UNIQUE,
  department_id BIGINT NOT NULL,
  CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_faculty_department FOREIGN KEY (department_id) REFERENCES departments(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS subjects (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  code VARCHAR(20) NOT NULL UNIQUE,
  credits INT NOT NULL, semester INT NOT NULL,
  course_id BIGINT NOT NULL,
  department_id BIGINT,
  faculty_id BIGINT,
  CONSTRAINT fk_subject_course FOREIGN KEY (course_id) REFERENCES courses(id),
  CONSTRAINT fk_subject_department FOREIGN KEY (department_id) REFERENCES departments(id),
  CONSTRAINT fk_subject_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS enrollments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  enrolled_date DATE, status VARCHAR(20),
  student_id BIGINT NOT NULL,
  subject_id BIGINT NOT NULL,
  CONSTRAINT uq_enrollment UNIQUE (student_id, subject_id),
  CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES students(id),
  CONSTRAINT fk_enrollment_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  attendance_date DATE NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('PRESENT','ABSENT','LATE')),
  remarks VARCHAR(300),
  student_id BIGINT NOT NULL,
  subject_id BIGINT NOT NULL,
  marked_by_id BIGINT,
  CONSTRAINT uq_attendance UNIQUE (student_id, subject_id, attendance_date),
  CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students(id),
  CONSTRAINT fk_attendance_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
  CONSTRAINT fk_attendance_faculty FOREIGN KEY (marked_by_id) REFERENCES faculty(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS examinations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL, exam_type VARCHAR(40),
  semester INT NOT NULL, start_date DATE, end_date DATE,
  max_marks INT NOT NULL,
  course_id BIGINT NOT NULL,
  CONSTRAINT fk_exam_course FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS results (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  marks_obtained DOUBLE NOT NULL, grade VARCHAR(5), remarks VARCHAR(300),
  student_id BIGINT NOT NULL,
  examination_id BIGINT NOT NULL,
  subject_id BIGINT NOT NULL,
  CONSTRAINT uq_result UNIQUE (student_id, examination_id, subject_id),
  CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES students(id),
  CONSTRAINT fk_result_exam FOREIGN KEY (examination_id) REFERENCES examinations(id),
  CONSTRAINT fk_result_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fees (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  semester INT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  due_date DATE, description VARCHAR(300),
  course_id BIGINT NOT NULL,
  CONSTRAINT uq_fee UNIQUE (course_id, semester),
  CONSTRAINT fk_fee_course FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fee_payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  amount_paid DECIMAL(12,2) NOT NULL,
  payment_date DATE NOT NULL,
  payment_mode VARCHAR(30), transaction_ref VARCHAR(80), status VARCHAR(20),
  student_id BIGINT NOT NULL,
  fee_id BIGINT NOT NULL,
  CONSTRAINT fk_payment_student FOREIGN KEY (student_id) REFERENCES students(id),
  CONSTRAINT fk_payment_fee FOREIGN KEY (fee_id) REFERENCES fees(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS timetable (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  day_of_week VARCHAR(15) NOT NULL,
  start_time TIME NOT NULL, end_time TIME NOT NULL, room VARCHAR(30),
  subject_id BIGINT NOT NULL,
  faculty_id BIGINT,
  course_id BIGINT NOT NULL,
  CONSTRAINT fk_timetable_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
  CONSTRAINT fk_timetable_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(id),
  CONSTRAINT fk_timetable_course FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS announcements (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  content VARCHAR(2000) NOT NULL,
  target_role VARCHAR(20), created_by VARCHAR(255),
  created_date DATE, active BOOLEAN
) ENGINE=InnoDB;
