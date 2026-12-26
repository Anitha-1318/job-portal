-- ============================================================================
-- Job Portal & Recruitment Platform - MySQL 8 Database Schema
-- Project: JV-BN-003 (DAS-BN-003)
-- Engine: InnoDB | Charset: utf8mb4
-- ============================================================================

CREATE DATABASE IF NOT EXISTS jobportal_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE jobportal_db;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(20),
    role VARCHAR(30) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. job_seeker_profiles
CREATE TABLE IF NOT EXISTS job_seeker_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    headline VARCHAR(255),
    summary TEXT,
    skills TEXT,
    experience TEXT,
    education TEXT,
    certifications TEXT,
    resume_url VARCHAR(500),
    profile_image VARCHAR(500),
    location VARCHAR(255),
    expected_salary DECIMAL(12,2),
    is_open_to_work BOOLEAN DEFAULT TRUE,
    user_id BIGINT NOT NULL,
    CONSTRAINT uk_job_seeker_user UNIQUE (user_id),
    CONSTRAINT fk_job_seeker_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_job_seeker_location (location),
    INDEX idx_job_seeker_open (is_open_to_work)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. employer_profiles
CREATE TABLE IF NOT EXISTS employer_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(255) NOT NULL,
    company_description TEXT,
    company_website VARCHAR(500),
    company_logo VARCHAR(500),
    industry VARCHAR(150),
    company_size VARCHAR(100),
    location VARCHAR(255),
    is_verified BOOLEAN DEFAULT FALSE,
    user_id BIGINT NOT NULL,
    CONSTRAINT uk_employer_user UNIQUE (user_id),
    CONSTRAINT fk_employer_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_employer_company_name (company_name),
    INDEX idx_employer_verified (is_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. jobs
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    requirements TEXT,
    responsibilities TEXT,
    location VARCHAR(255),
    job_type VARCHAR(30),
    experience_level VARCHAR(30),
    salary_min DECIMAL(12,2),
    salary_max DECIMAL(12,2),
    currency VARCHAR(10),
    positions INT DEFAULT 1,
    status VARCHAR(30),
    views INT DEFAULT 0,
    applications_count INT DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME,
    expires_at DATETIME,
    employer_id BIGINT NOT NULL,
    CONSTRAINT fk_jobs_employer FOREIGN KEY (employer_id) REFERENCES employer_profiles(id) ON DELETE CASCADE,
    INDEX idx_jobs_employer (employer_id),
    INDEX idx_jobs_status (status),
    INDEX idx_jobs_type (job_type),
    INDEX idx_jobs_exp (experience_level),
    INDEX idx_jobs_location (location),
    INDEX idx_jobs_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. applications
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    status VARCHAR(30),
    cover_letter TEXT,
    resume_url VARCHAR(500),
    notes TEXT,
    applied_at DATETIME,
    updated_at DATETIME,
    job_id BIGINT NOT NULL,
    job_seeker_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT uk_applications_job_seeker UNIQUE (job_id, job_seeker_id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_job_seeker FOREIGN KEY (job_seeker_id) REFERENCES job_seeker_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_applications_job (job_id),
    INDEX idx_applications_job_seeker (job_seeker_id),
    INDEX idx_applications_user (user_id),
    INDEX idx_applications_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. job_alerts
CREATE TABLE IF NOT EXISTS job_alerts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    keywords VARCHAR(500),
    location VARCHAR(255),
    job_type VARCHAR(30),
    frequency VARCHAR(30),
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_job_alerts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_job_alerts_user (user_id),
    INDEX idx_job_alerts_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. saved_jobs
CREATE TABLE IF NOT EXISTS saved_jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    saved_at DATETIME,
    user_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    CONSTRAINT uk_saved_jobs_user_job UNIQUE (user_id, job_id),
    CONSTRAINT fk_saved_jobs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_jobs_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    INDEX idx_saved_jobs_user (user_id),
    INDEX idx_saved_jobs_job (job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
