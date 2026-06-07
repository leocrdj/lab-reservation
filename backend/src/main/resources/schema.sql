CREATE DATABASE IF NOT EXISTS lab_reservation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE lab_reservation;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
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

-- 公告表
CREATE TABLE IF NOT EXISTS `notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `type` VARCHAR(20) NOT NULL DEFAULT 'notice' COMMENT '类型：important-重要，notice-通知，info-信息，warning-提醒',
    `user_id` BIGINT NOT NULL COMMENT '发布者ID',
    `likes` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 公告评论表
CREATE TABLE IF NOT EXISTS `notice_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `notice_id` BIGINT NOT NULL COMMENT '公告ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_notice_id` (`notice_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告评论表';

-- 公告点赞表
CREATE TABLE IF NOT EXISTS `notice_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `notice_id` BIGINT NOT NULL COMMENT '公告ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notice_user` (`notice_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告点赞表';

-- 插入示例公告数据
INSERT INTO `notice` (`title`, `content`, `type`, `user_id`) VALUES
('实验室预约系统正式上线', '实验室预约管理系统已正式上线运行，请各位同学和老师注册账号后使用。如有问题请联系管理员。', 'important', 1),
('关于实验室使用规范的通知', '请各位同学在使用实验室时遵守以下规范：1. 按预约时间使用，不得超时；2. 使用完毕后请清理实验台面；3. 如发现设备故障请及时报修；4. 严禁携带食物进入实验室。', 'notice', 1),
('暑期实验室开放时间调整', '暑期期间（7月1日至8月31日），实验室开放时间调整为：周一至周五 8:00-17:00，周末不开放。请同学们合理安排实验时间。', 'info', 1),
('系统维护通知', '系统将于每周日凌晨2:00-4:00进行例行维护，维护期间将暂停预约服务，请提前做好安排。', 'warning', 1);
