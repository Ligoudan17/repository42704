-- =============================================
-- 培训管理系统数据库初始化脚本
-- 数据库: training_db
-- 字符集: utf8mb4
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS training_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE training_db;

-- =============================================
-- 角色表 (roles)
-- =============================================
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认角色
INSERT INTO roles (name, description) VALUES 
('ROLE_ADMIN', '系统管理员 - 拥有系统全部权限'),
('ROLE_INSTRUCTOR', '讲师 - 负责课程教学和管理'),
('ROLE_STUDENT', '学员 - 学习课程和参与培训');

-- =============================================
-- 用户表 (users)
-- =============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATETIME,
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(500),
    id_card VARCHAR(20),
    avatar TEXT,
    enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 用户角色关联表 (user_roles)
-- =============================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 讲师表 (instructors)
-- =============================================
CREATE TABLE IF NOT EXISTS instructors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    phone VARCHAR(20),
    email VARCHAR(100),
    id_card VARCHAR(20),
    department VARCHAR(100),
    position VARCHAR(100),
    title VARCHAR(100),
    education VARCHAR(50),
    major VARCHAR(100),
    years_of_experience INT,
    bio TEXT,
    expertise TEXT,
    certifications TEXT,
    avatar VARCHAR(255),
    work_status VARCHAR(50),
    join_date DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 课程表 (courses)
-- =============================================
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50),
    description TEXT,
    objectives TEXT,
    syllabus TEXT,
    duration INT,
    duration_unit VARCHAR(20),
    price DECIMAL(10, 2) DEFAULT 0.00,
    max_students INT,
    min_students INT,
    instructor_id BIGINT,
    status VARCHAR(20) DEFAULT 'DRAFT',
    start_date DATE,
    end_date DATE,
    location VARCHAR(200),
    materials TEXT,
    category VARCHAR(100),
    credits INT,
    prerequisites TEXT,
    image_url VARCHAR(500),
    sort_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (instructor_id) REFERENCES instructors(id),
    INDEX idx_status (status),
    INDEX idx_category (category),
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_start_date (start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 课程安排表 (schedules)
-- =============================================
CREATE TABLE IF NOT EXISTS schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    instructor_id BIGINT,
    date DATE,
    start_time TIME,
    end_time TIME,
    day_of_week VARCHAR(20),
    location VARCHAR(200),
    room VARCHAR(100),
    content TEXT,
    notes TEXT,
    status VARCHAR(20) DEFAULT 'SCHEDULED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (instructor_id) REFERENCES instructors(id),
    INDEX idx_course_id (course_id),
    INDEX idx_instructor_id (instructor_id),
    INDEX idx_date (date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 报名记录表 (enrollments)
-- =============================================
CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    enrollment_no VARCHAR(50) UNIQUE,
    price DECIMAL(10, 2) DEFAULT 0.00,
    paid_amount DECIMAL(10, 2) DEFAULT 0.00,
    payment_status VARCHAR(20) DEFAULT 'UNPAID',
    enrollment_date DATETIME,
    payment_date DATETIME,
    payment_method VARCHAR(50),
    notes TEXT,
    completed BOOLEAN DEFAULT FALSE,
    completion_date DATETIME,
    final_score DECIMAL(5, 2),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_status (status),
    INDEX idx_enrollment_no (enrollment_no),
    UNIQUE KEY uk_student_course (student_id, course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 考勤记录表 (attendances)
-- =============================================
CREATE TABLE IF NOT EXISTS attendances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    schedule_id BIGINT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    attendance_time DATETIME,
    status VARCHAR(20) DEFAULT 'PENDING',
    check_in_type VARCHAR(20),
    check_in_time DATETIME,
    check_out_time DATETIME,
    check_in_location VARCHAR(200),
    check_out_location VARCHAR(200),
    notes TEXT,
    marked_by VARCHAR(100),
    marked_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(id),
    FOREIGN KEY (schedule_id) REFERENCES schedules(id),
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    INDEX idx_enrollment_id (enrollment_id),
    INDEX idx_schedule_id (schedule_id),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_status (status),
    INDEX idx_attendance_time (attendance_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 成绩表 (grades)
-- =============================================
CREATE TABLE IF NOT EXISTS grades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    assessment_name VARCHAR(200),
    assessment_type VARCHAR(50),
    score DECIMAL(5, 2),
    max_score DECIMAL(5, 2),
    grade VARCHAR(10),
    comments TEXT,
    weight INT,
    assessment_date DATETIME,
    graded_by VARCHAR(100),
    graded_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(id),
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    INDEX idx_enrollment_id (enrollment_id),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 证书表 (certificates)
-- =============================================
CREATE TABLE IF NOT EXISTS certificates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_no VARCHAR(50) NOT NULL UNIQUE,
    enrollment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    certificate_type VARCHAR(50),
    certificate_name VARCHAR(200),
    status VARCHAR(20) DEFAULT 'PENDING',
    issue_date DATETIME,
    expiry_date DATETIME,
    description TEXT,
    issued_by VARCHAR(100),
    verified_by VARCHAR(100),
    certificate_image TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(id),
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    INDEX idx_certificate_no (certificate_no),
    INDEX idx_student_id (student_id),
    INDEX idx_course_id (course_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- 插入测试数据
-- =============================================

-- 插入测试课程
INSERT INTO courses (name, code, description, duration, duration_unit, price, max_students, min_students, status, category, credits) VALUES
('Java基础编程', 'JAVA-001', 'Java语言基础入门课程，适合零基础学员学习。', 40, '课时', 0.00, 50, 5, 'PUBLISHED', '编程开发', 3),
('Web前端开发', 'WEB-001', 'HTML、CSS、JavaScript前端开发技术课程。', 30, '课时', 0.00, 40, 5, 'PUBLISHED', '编程开发', 2),
('数据库设计与开发', 'DB-001', 'MySQL数据库设计与SQL开发实战课程。', 24, '课时', 0.00, 30, 5, 'PUBLISHED', '数据库', 2),
('Python数据分析', 'PY-001', 'Python语言基础与数据分析实战课程。', 36, '课时', 0.00, 35, 5, 'PUBLISHED', '数据分析', 3),
('Spring Boot实战', 'SB-001', 'Spring Boot框架实战开发课程。', 48, '课时', 0.00, 30, 5, 'PUBLISHED', '编程开发', 4);

-- 显示完成信息
SELECT '数据库初始化完成！' AS message;
SELECT '默认登录账户：' AS info;
SELECT '管理员: admin / admin123' AS admin;
SELECT '学员: student / student123' AS student;
SELECT '学员2: student2 / student123' AS student2;
SELECT '讲师: instructor / instructor123' AS instructor;