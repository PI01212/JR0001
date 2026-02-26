use heart_health;

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',

                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
CREATE TABLE `student` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                           `student_number` VARCHAR(50) NOT NULL COMMENT '学号（唯一）',
                           `student_name` VARCHAR(100) NOT NULL COMMENT '学生姓名',
                           `account` VARCHAR(50) NOT NULL COMMENT '账号昵称',
                           `password_hash` VARCHAR(255) NOT NULL COMMENT '加密后的密码',
                           `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
                           `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
                           `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
                           `gender` TINYINT DEFAULT NULL COMMENT '性别：0-未知，1-男，2-女',
                           `enrollment_date` DATE DEFAULT NULL COMMENT '入学日期',
                           `college` VARCHAR(100) DEFAULT NULL COMMENT '学院',
                           `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
                           `class_name` VARCHAR(50) DEFAULT NULL COMMENT '班级名称',
                           `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
                           `education_level` VARCHAR(20) DEFAULT NULL COMMENT '学历层次：如 本科、硕士、博士',
                           `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_student_number` (`student_number`),
                           UNIQUE KEY `uk_account` (`account`),
                           KEY `idx_college_major` (`college`, `major`),
                           KEY `idx_class_name` (`class_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生信息表';
alter table student
    add role varchar(50) null comment '角色';
alter table user
    add role varchar(50) null comment '角色';


-- 心理问卷主表
CREATE TABLE `psychological_questionnaire` (
                                               `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
                                               `title` VARCHAR(100) NOT NULL COMMENT '问卷标题',
                                               `description` TEXT COMMENT '问卷描述',
                                               `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已关闭',
                                               `created_by` BIGINT NOT NULL COMMENT '创建人（管理员ID）',
                                               `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                               `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                               PRIMARY KEY (`id`),
                                               INDEX `idx_status` (`status`),
                                               INDEX `idx_created_by` (`created_by`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心理问卷表';

-- 问卷题目表
CREATE TABLE `question` (
                            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '题目ID',
                            `questionnaire_id` BIGINT NOT NULL COMMENT '所属问卷ID',
                            `type` TINYINT NOT NULL COMMENT '题型：1-单选，2-多选，3-量表(Likert)，4-简答',
                            `content` TEXT NOT NULL COMMENT '题干内容',
                            `required` BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否必答',
                            `options` JSON COMMENT '选项（JSON数组，如["A. 很不同意", "B. 不同意", ...]）',
                            `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序序号',
                            `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            PRIMARY KEY (`id`),
                            INDEX `idx_questionnaire_id` (`questionnaire_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问卷题目表';

-- 答卷主表（一次填写）
CREATE TABLE `answer_sheet` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '答卷ID',
                                `questionnaire_id` BIGINT NOT NULL COMMENT '问卷ID',
                                `student_id` BIGINT NOT NULL COMMENT '学生ID',
                                `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
                                `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-已提交（通常不存草稿）',
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_student_questionnaire` (`student_id`, `questionnaire_id`), -- 防止重复提交
                                INDEX `idx_questionnaire_id` (`questionnaire_id`),
                                INDEX `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答卷表';

-- 答案明细表（每题一个答案）
CREATE TABLE `answer` (
                          `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '答案ID',
                          `answer_sheet_id` BIGINT NOT NULL COMMENT '所属答卷ID',
                          `question_id` BIGINT NOT NULL COMMENT '题目ID',
                          `answer_text` TEXT COMMENT '答案内容：
    - 单选/量表：存储选项索引（如 "1"）或值（如 "A"）
    - 多选：JSON数组字符串（如 "[\"A\",\"C\"]"）或逗号分隔（如 "A,C"）
    - 简答：直接存储文本',
                          `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          PRIMARY KEY (`id`),
                          INDEX `idx_answer_sheet_id` (`answer_sheet_id`),
                          INDEX `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答案明细表';


CREATE TABLE news (
                      id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '新闻ID',
                      title VARCHAR(255) NOT NULL COMMENT '新闻标题',
                      content LONGTEXT NOT NULL COMMENT '新闻富文本内容（含HTML等）',
                      image_url VARCHAR(512) COMMENT '封面图片URL（推荐存路径而非二进制）',
                      created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                      updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='新闻表（支持富文本）';

CREATE TABLE appointment_request (
                                     id BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约记录ID，Long类型',

                                     student_id BIGINT NOT NULL COMMENT '关联学生表的ID',

                                     appointment_time DATETIME NOT NULL COMMENT '学生希望的咨询时间',
                                     consultation_topic TEXT NOT NULL COMMENT '咨询主题或内容',

                                     status ENUM('pending', 'approved', 'rejected', 'completed', 'cancelled')
                                         NOT NULL DEFAULT 'pending' COMMENT '状态：待处理/已通过/已驳回/已完成/已取消',

                                     rejection_reason TEXT NULL COMMENT '驳回理由（仅当状态为 rejected 时有效）',

                                     created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请创建时间',
                                     updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',

                                     PRIMARY KEY (id),
                                     FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生预约申请表';

-- 问题表（树洞帖子）
CREATE TABLE posts (
                       post_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       student_id BIGINT NOT NULL,
                       title VARCHAR(255) NOT NULL,
                       content TEXT NOT NULL,
                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                       updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE
);

-- 回答表
CREATE TABLE replies (
                         reply_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         post_id BIGINT NOT NULL,
                         student_id BIGINT NOT NULL,
                         content TEXT NOT NULL,
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         FOREIGN KEY (post_id) REFERENCES posts(post_id) ON DELETE CASCADE,
                         FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE
);