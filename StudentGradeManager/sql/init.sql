CREATE DATABASE IF NOT EXISTS student_grade_manager
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE student_grade_manager;

CREATE TABLE IF NOT EXISTS student (
    id VARCHAR(32) NOT NULL COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    class_name VARCHAR(50) NOT NULL COMMENT '班级',
    updated_by VARCHAR(50) NOT NULL COMMENT '最近操作人',
    updated_at DATETIME NOT NULL COMMENT '最近修改时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS score (
    student_id VARCHAR(32) NOT NULL COMMENT '学号',
    subject VARCHAR(50) NOT NULL COMMENT '科目',
    score DECIMAL(5, 2) NOT NULL COMMENT '成绩',
    PRIMARY KEY (student_id, subject),
    CONSTRAINT chk_score_range CHECK (score >= 0 AND score <= 100),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id)
        REFERENCES student (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
