-- ============================================================================
-- AlumniConnect MySQL Database Initialization Script
-- Database: alumniconnect_db
-- Engine: InnoDB | Charset: utf8mb4
-- ============================================================================

CREATE DATABASE IF NOT EXISTS alumniconnect_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE alumniconnect_db;

-- ----------------------------------------------------------------------------
-- 1. users
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ALUMNI', 'ADMIN') NOT NULL,
    department VARCHAR(100) NOT NULL,
    graduation_year INT NOT NULL,
    account_status ENUM('ACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    alumni_verification_status ENUM('NOT_APPLICABLE', 'PENDING', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'NOT_APPLICABLE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_department (department),
    INDEX idx_users_grad_year (graduation_year),
    INDEX idx_users_verification (alumni_verification_status),
    INDEX idx_users_full_name (full_name)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. student_profiles
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    profile_picture_url VARCHAR(500),
    institution VARCHAR(200),
    skills TEXT,
    bio TEXT,
    location VARCHAR(150),
    current_academic_year VARCHAR(50),
    course VARCHAR(150),
    technical_interests TEXT,
    career_interests TEXT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_student_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_student_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_student_location (location)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. alumni_profiles
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS alumni_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    profile_picture_url VARCHAR(500),
    institution VARCHAR(200),
    skills TEXT,
    bio TEXT,
    location VARCHAR(150),
    current_company VARCHAR(150),
    current_designation VARCHAR(150),
    industry VARCHAR(120),
    previous_employment TEXT,
    professional_experience TEXT,
    linkedin_url VARCHAR(300),
    available_for_mentorship BOOLEAN NOT NULL DEFAULT FALSE,
    mentorship_topics TEXT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_alumni_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_alumni_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_alumni_company (current_company),
    INDEX idx_alumni_industry (industry),
    INDEX idx_alumni_location (location)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. connection_requests
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS connection_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    message VARCHAR(500),
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_conn_req_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conn_req_receiver FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_conn_req_receiver_status (receiver_id, status),
    INDEX idx_conn_req_sender_receiver (sender_id, receiver_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. connections
-- Canonical pair ordering (user_one_id < user_two_id) prevents duplicate connections
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS connections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_one_id BIGINT NOT NULL,
    user_two_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_connections_pair UNIQUE (user_one_id, user_two_id),
    CONSTRAINT fk_connections_user_one FOREIGN KEY (user_one_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_connections_user_two FOREIGN KEY (user_two_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_connections_user_one (user_one_id),
    INDEX idx_connections_user_two (user_two_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. job_postings
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_postings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    posted_by_id BIGINT NOT NULL,
    job_title VARCHAR(180) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    job_description TEXT NOT NULL,
    location VARCHAR(150) NOT NULL,
    employment_type ENUM('FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'CONTRACT', 'REMOTE') NOT NULL,
    required_skills TEXT,
    application_deadline DATE,
    contact_info VARCHAR(200),
    status ENUM('ACTIVE', 'CLOSED', 'EXPIRED') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_jobs_posted_by FOREIGN KEY (posted_by_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_jobs_title (job_title),
    INDEX idx_jobs_company (company_name),
    INDEX idx_jobs_location (location),
    INDEX idx_jobs_status (status)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. job_applications
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    cover_note TEXT,
    resume_or_portfolio_url VARCHAR(300),
    status ENUM('SUBMITTED', 'REVIEWED', 'SHORTLISTED', 'REJECTED') NOT NULL DEFAULT 'SUBMITTED',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_job_applicant UNIQUE (job_id, applicant_id),
    CONSTRAINT fk_job_app_job FOREIGN KEY (job_id) REFERENCES job_postings(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_app_applicant FOREIGN KEY (applicant_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_job_app_applicant (applicant_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. posts (Professional Updates Feed)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author_id BIGINT NOT NULL,
    category ENUM('JOB_ANNOUNCEMENT', 'CAREER_ACHIEVEMENT', 'INTERNSHIP', 'CERTIFICATION', 'MILESTONE', 'MENTORSHIP', 'GENERAL') NOT NULL DEFAULT 'GENERAL',
    title VARCHAR(200),
    content TEXT NOT NULL,
    moderation_status ENUM('VISIBLE', 'HIDDEN', 'REMOVED') NOT NULL DEFAULT 'VISIBLE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_posts_author (author_id),
    INDEX idx_posts_created_at (created_at),
    INDEX idx_posts_moderation (moderation_status)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 9. post_likes
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS post_likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_post_like_user UNIQUE (post_id, user_id),
    CONSTRAINT fk_post_likes_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    CONSTRAINT fk_post_likes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 10. post_comments
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS post_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_post_comments_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
    CONSTRAINT fk_post_comments_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_post_comments_post (post_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 11. messages
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_receiver FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_messages_sender_receiver (sender_id, receiver_id),
    INDEX idx_messages_receiver_read (receiver_id, is_read),
    INDEX idx_messages_created_at (created_at)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 12. discussions
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS discussions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author_id BIGINT NOT NULL,
    category ENUM('CAREER_GUIDANCE', 'PLACEMENT_PREPARATION', 'TECHNICAL_DISCUSSIONS', 'HIGHER_EDUCATION', 'ALUMNI_EXPERIENCES', 'INTERNSHIPS_AND_JOBS') NOT NULL,
    title VARCHAR(220) NOT NULL,
    content TEXT NOT NULL,
    moderation_status ENUM('VISIBLE', 'HIDDEN', 'REMOVED') NOT NULL DEFAULT 'VISIBLE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_discussions_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_discussions_category (category),
    INDEX idx_discussions_title (title),
    INDEX idx_discussions_created_at (created_at)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 13. discussion_replies
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS discussion_replies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    discussion_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_disc_replies_discussion FOREIGN KEY (discussion_id) REFERENCES discussions(id) ON DELETE CASCADE,
    CONSTRAINT fk_disc_replies_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_discussion_replies_disc (discussion_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 14. notifications
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type ENUM('CONNECTION_REQUEST', 'CONNECTION_ACCEPTED', 'NEW_MESSAGE', 'JOB_APPLICATION', 'POST_LIKE', 'POST_COMMENT', 'DISCUSSION_REPLY', 'ALUMNI_VERIFIED', 'ACCOUNT_NOTICE', 'REPORT_UPDATE') NOT NULL,
    title VARCHAR(180) NOT NULL,
    message VARCHAR(500) NOT NULL,
    reference_id BIGINT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read),
    INDEX idx_notifications_created_at (created_at)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 15. reports
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reporter_id BIGINT NOT NULL,
    target_type ENUM('POST', 'DISCUSSION', 'DISCUSSION_REPLY', 'JOB_POSTING', 'USER') NOT NULL,
    target_id BIGINT NOT NULL,
    reason VARCHAR(150) NOT NULL,
    details TEXT,
    status ENUM('PENDING', 'APPROVED_REMOVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    reviewed_by_id BIGINT,
    resolution_note VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_reports_reviewer FOREIGN KEY (reviewed_by_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_reports_status (status),
    INDEX idx_reports_target (target_type, target_id)
) ENGINE=InnoDB;
