-- 数据库初始化脚本
-- 1. 创建数据库
DROP DATABASE IF EXISTS smart_campus;
CREATE DATABASE smart_campus CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_campus;

-- 2.1 学生表
DROP TABLE IF EXISTS `sys_student`;
CREATE TABLE `sys_student` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL DEFAULT '123456' COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像',
  `role_key` varchar(20) DEFAULT 'student' COMMENT '角色',
  
  `student_number` varchar(50) NOT NULL COMMENT '学号',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `class_name` varchar(50) DEFAULT NULL COMMENT '班级',
  `tags` varchar(500) DEFAULT '[]' COMMENT 'AI画像标签',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_student_no` (`student_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 2.2 教师表
DROP TABLE IF EXISTS `sys_teacher`;
CREATE TABLE `sys_teacher` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL DEFAULT '123456' COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像',
  `role_key` varchar(20) DEFAULT 'teacher' COMMENT '角色',

  `employee_number` varchar(50) NOT NULL COMMENT '工号',
  `title` varchar(50) DEFAULT NULL COMMENT '职称',
  `college` varchar(100) DEFAULT NULL COMMENT '学院',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_emp_no` (`employee_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 2.3 管理员表
DROP TABLE IF EXISTS `sys_admin`;
CREATE TABLE `sys_admin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL DEFAULT '123456' COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像',
  `role_key` varchar(20) DEFAULT 'admin' COMMENT '角色',
  
  `admin_level` tinyint(4) DEFAULT 1 COMMENT '1=普通, 2=超级',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 3. 校园资产表
DROP TABLE IF EXISTS `campus_asset`;
CREATE TABLE `campus_asset` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `asset_name` varchar(100) NOT NULL COMMENT '资产名称',
  `category` tinyint(4) NOT NULL COMMENT '分类: 1=教室, 2=会议室, 3=实验室, 4=设备',
  `image_url` varchar(255) DEFAULT '' COMMENT '实景图URL',
  `description` varchar(500) DEFAULT '' COMMENT '资源详情描述',
  `location` varchar(100) DEFAULT NULL COMMENT '位置',
  `capacity` int(11) DEFAULT 0 COMMENT '容量',
  `status` tinyint(4) DEFAULT 0 COMMENT '状态: 0=空闲, 1=占用, 2=维修中',
  `manager_id` bigint(20) DEFAULT NULL COMMENT '负责人ID',
  `manager_role` varchar(20) DEFAULT 'teacher' COMMENT '负责人角色',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园资产表';

-- 3.5 座位表
DROP TABLE IF EXISTS `campus_seat`;
CREATE TABLE `campus_seat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `asset_id` bigint(20) NOT NULL COMMENT '所属资源ID',
  `seat_number` varchar(20) NOT NULL COMMENT '座位号',
  `x_coord` int(11) NOT NULL DEFAULT 0 COMMENT 'X坐标(Grid Col)',
  `y_coord` int(11) NOT NULL DEFAULT 0 COMMENT 'Y坐标(Grid Row)',
  `type` tinyint(4) DEFAULT 0 COMMENT '0=普通, 1=靠窗, 2=带电源',
  `status` tinyint(4) DEFAULT 0 COMMENT '0=空闲, 1=占用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位表';

-- 4. 办事/工作流申请表
DROP TABLE IF EXISTS `workflow_request`;
CREATE TABLE `workflow_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `user_role` varchar(20) NOT NULL DEFAULT 'student' COMMENT '申请人角色: student, teacher', 
  `type` varchar(20) NOT NULL COMMENT '类型: leave(请假), booking(预约), repair(报修)',
  `title` varchar(100) NOT NULL COMMENT '申请标题',
  `reason` varchar(500) DEFAULT NULL COMMENT '申请理由',
  `target_id` bigint(20) DEFAULT NULL COMMENT '关联目标ID(如资产ID)',
  `seat_id` bigint(20) DEFAULT NULL COMMENT '关联座位ID',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `status` varchar(20) DEFAULT 'pending' COMMENT '状态: pending, approved, rejected, completed',
  `audit_comment` varchar(200) DEFAULT NULL COMMENT '审批意见',
  `auditor_id` bigint(20) DEFAULT NULL COMMENT '审批人ID',
  `auditor_role` varchar(20) DEFAULT NULL COMMENT '审批人角色',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流申请表';

-- ... (Existing audit, knowledge base, chat tables) ...
-- (Keeping them as is, just appending seat insert below)

-- 5. 审批记录表
DROP TABLE IF EXISTS `workflow_audit`;
CREATE TABLE `workflow_audit` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `request_id` bigint(20) NOT NULL,
  `auditor_id` bigint(20) NOT NULL,
  `result` tinyint(4) NOT NULL COMMENT '1=通过, 2=驳回',
  `comment` varchar(500) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 6. AI知识库表
DROP TABLE IF EXISTS `ai_knowledge_base`;
CREATE TABLE `ai_knowledge_base` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `file_name` varchar(100) NOT NULL COMMENT '文件名',
  `file_url` varchar(255) NOT NULL COMMENT '文件路径',
  `file_type` varchar(20) DEFAULT 'pdf' COMMENT '文档类型',
  `summary` varchar(500) DEFAULT NULL COMMENT '文档摘要',
  `parse_status` tinyint(4) DEFAULT 0 COMMENT '0=待解析, 1=已解析, 2=失败',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI知识库表';

-- 7. AI会话记录表
DROP TABLE IF EXISTS `ai_chat_session`;
CREATE TABLE `ai_chat_session` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `user_role` varchar(20) NOT NULL DEFAULT 'student',
  `title` varchar(100) DEFAULT '新会话',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `ai_chat_message`;
CREATE TABLE `ai_chat_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `session_id` bigint(20) NOT NULL,
  `role` varchar(20) NOT NULL COMMENT 'user/assistant',
  `content` text NOT NULL,
  `type` varchar(20) DEFAULT 'text' COMMENT 'text/image/card',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==========================================
-- 初始数据导入 (Seed Data)
-- ==========================================

-- 1. 学生
INSERT INTO `sys_student` (`username`, `real_name`, `role_key`, `student_number`, `major`, `class_name`, `tags`) VALUES
('student', '王同学', 'student', '2023001', '计算机科学与技术', '2301班', '["大三", "考研党", "图书馆常客"]');

-- 2. 教师
INSERT INTO `sys_teacher` (`username`, `real_name`, `role_key`, `employee_number`, `title`, `college`) VALUES
('teacher', '林冲老师', 'teacher', 'T001', '讲师', '信息工程学院'),
('teacher_zhang', '张教授', 'teacher', 'T002', '教授', '计算机学院');

-- 3. 管理员
INSERT INTO `sys_admin` (`username`, `real_name`, `role_key`, `admin_level`) VALUES
('admin', '系统管理员', 'admin', 2);

-- 4. 资产
INSERT INTO `campus_asset` (`asset_name`, `category`, `status`, `description`, `location`, `capacity`) VALUES
('图书馆研讨室 A', 2, 0, '适合小组讨论，配有白板', '图书馆 3F', 6),
('图书馆自习区', 2, 0, '图书馆公共自习区域，仅限单人座位', '图书馆 2F', 100),
('第3计算机实验室', 1, 0, '高性能工作站，适合深度学习课程', '实验楼 B102', 40),
('活动中心大礼堂', 2, 1, '已被占用，举办迎新晚会', '活动中心 1F', 500),
('高清投影仪 (便携)', 4, 0, '教学用便携投影', '教务处物资室', 1),
('南区篮球场 1号', 1, 2, '地面维护中，暂停开放', '南区操场', 20);

-- 4.1 座位数据 (For 图书馆研讨室 A, ID=1. Assuming 3x2 grid)
INSERT INTO `campus_seat` (`asset_id`, `seat_number`, `x_coord`, `y_coord`, `type`, `status`) VALUES
(1, 'A01', 1, 1, 1, 0), -- 靠窗
(1, 'A02', 1, 2, 2, 0), -- 电源
(1, 'B01', 2, 1, 0, 0),
(1, 'B02', 2, 2, 2, 0), -- 电源
(1, 'C01', 3, 1, 1, 0), -- 靠窗
(1, 'C02', 3, 2, 0, 1), -- 占用

-- 4.2 自习区座位 (Asset ID usually 6 based on insertion order, but we should be careful. Let's assume 2 for simplicity if auto_increment lines up, but actually it was 183... IDs might vary.
-- SAFE GUARD: We will rely on the user running the script fresh.
-- If Library Study Area is the 2nd inserted item in that batch, its ID depends on previous state.
-- For standard auto inc from 1: Room A=1, Study Area=2.
(2, 'S01', 1, 1, 1, 0),
(2, 'S02', 1, 2, 1, 0),
(2, 'S03', 1, 3, 0, 0),
(2, 'S04', 1, 4, 2, 0),
(2, 'S05', 2, 1, 1, 0),
(2, 'S06', 2, 2, 1, 0);

-- 5. 申请
INSERT INTO `workflow_request` (`user_id`, `user_role`, `type`, `title`, `reason`, `status`, `seat_id`, `create_time`) VALUES
(1, 'student', 'leave', '病假申请', '感冒发烧', 'pending', NULL, NOW() - INTERVAL 2 HOUR);

-- 6. 课程表 (Simplified)
DROP TABLE IF EXISTS `sys_course`;
CREATE TABLE `sys_course` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `course_name` varchar(100) NOT NULL,
  `teacher_name` varchar(50) DEFAULT NULL,
  `location` varchar(100) DEFAULT NULL,
  `day_of_week` tinyint(4) NOT NULL COMMENT '1=Mon, ..., 7=Sun',
  `period_start` tinyint(2) NOT NULL,
  `period_end` tinyint(2) NOT NULL,
  `student_id` bigint(20) DEFAULT NULL COMMENT 'Simplified: linked to student directly',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

INSERT INTO `sys_course` (`course_name`, `day_of_week`, `period_start`, `period_end`, `student_id`) VALUES
('高等数学', 1, 1, 2, 1),
('操作系统', 1, 5, 6, 1),
('大学英语', 2, 1, 2, 1),
('计算机组成', 2, 3, 4, 1),
('形势与政策', 2, 7, 8, 1),
('数据结构', 3, 1, 2, 1),
('体育', 3, 3, 4, 1),
('Java程序设计', 4, 3, 4, 1),
('Web开发技术', 4, 5, 6, 1),
('马克思原理', 5, 1, 2, 1);
