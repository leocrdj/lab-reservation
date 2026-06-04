CREATE DATABASE IF NOT EXISTS lab_reservation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE lab_reservation;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT-学生，ADMIN-管理员',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 实验室表
CREATE TABLE IF NOT EXISTS `lab` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '实验室ID',
    `name` VARCHAR(100) NOT NULL COMMENT '实验室名称',
    `location` VARCHAR(200) DEFAULT NULL COMMENT '实验室位置',
    `capacity` INT DEFAULT 0 COMMENT '容纳人数',
    `equipment` VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
    `description` TEXT DEFAULT NULL COMMENT '实验室描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-不可用，1-可用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- 预约记录表
CREATE TABLE IF NOT EXISTS `reservation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `lab_id` BIGINT NOT NULL COMMENT '实验室ID',
    `reserve_date` DATE NOT NULL COMMENT '预约日期',
    `time_slot` VARCHAR(50) NOT NULL COMMENT '时间段',
    `purpose` VARCHAR(500) DEFAULT NULL COMMENT '预约目的',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝，3-已取消',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_lab_id` (`lab_id`),
    KEY `idx_reserve_date` (`reserve_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- 插入管理员账号（密码: admin123）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '系统管理员', 'ADMIN');

-- 插入示例实验室数据
INSERT INTO `lab` (`name`, `location`, `capacity`, `equipment`, `description`, `status`) VALUES
('物理实验室A', '理工楼301', 40, '示波器、信号发生器、万用表', '基础物理实验专用教室，配备完善的电学实验设备', 1),
('化学实验室B', '理工楼205', 30, '通风橱、分析天平、分光光度计', '化学分析实验专用，配备通风系统', 1),
('计算机实验室C', '信息楼501', 60, '台式电脑60台、投影仪', '程序设计与软件实验专用机房', 1),
('电子实验室D', '理工楼402', 35, '焊台、示波器、逻辑分析仪', '电子电路与嵌入式开发实验', 1),
('生物实验室E', '生科楼103', 25, '显微镜、培养箱、离心机', '生物科学与生物技术实验', 1);
