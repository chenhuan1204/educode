-- ================================================
-- 程序设计闯关系统数据库表结构
-- ================================================

-- ----------------------------
-- 1. 关卡表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `program_level` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '关卡ID',
    `level_code` VARCHAR(50) NOT NULL COMMENT '关卡编号',
    `level_name` VARCHAR(100) NOT NULL COMMENT '关卡名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '关卡描述',
    `language` VARCHAR(20) NOT NULL COMMENT '编程语言(C++/Java/Python/JavaScript等)',
    `difficulty` INT(2) NOT NULL DEFAULT 1 COMMENT '难度级别(1-简单,2-中等,3-困难,4-专家)',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类(算法/数据结构/面向对象等)',
    `content` TEXT COMMENT '题目内容(详细描述)',
    `input_description` TEXT COMMENT '输入说明',
    `output_description` TEXT COMMENT '输出说明',
    `sample_input` TEXT COMMENT '示例输入',
    `sample_output` TEXT COMMENT '示例输出',
    `hint` TEXT COMMENT '提示信息',
    `time_limit` INT(10) DEFAULT 1000 COMMENT '时间限制(毫秒)',
    `memory_limit` INT(10) DEFAULT 128 COMMENT '内存限制(MB)',
    `pass_score` INT(10) DEFAULT 100 COMMENT '通过积分',
    `sort_order` INT(10) DEFAULT 0 COMMENT '顺序号',
    `status` INT(2) DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
    `pass_count` INT(10) DEFAULT 0 COMMENT '通过人数',
    `submit_count` INT(10) DEFAULT 0 COMMENT '提交人数',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_level_code` (`level_code`),
    KEY `idx_language` (`language`),
    KEY `idx_difficulty` (`difficulty`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='程序设计关卡表';

-- ----------------------------
-- 2. 测试用例表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `program_test_case` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '测试用例ID',
    `level_id` BIGINT(20) NOT NULL COMMENT '关卡ID',
    `input` TEXT COMMENT '测试输入',
    `expected_output` TEXT COMMENT '期望输出',
    `is_sample` INT(2) DEFAULT 0 COMMENT '是否为示例(0-否,1-是)',
    `sort_order` INT(10) DEFAULT 0 COMMENT '顺序号',
    `status` INT(2) DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_level_id` (`level_id`),
    KEY `idx_is_sample` (`is_sample`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试用例表';

-- ----------------------------
-- 3. 代码提交记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `program_submission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '提交ID',
    `level_id` BIGINT(20) NOT NULL COMMENT '关卡ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `language` VARCHAR(20) NOT NULL COMMENT '编程语言',
    `code` TEXT NOT NULL COMMENT '提交代码',
    `status` INT(2) DEFAULT 0 COMMENT '判题状态(0-等待判题,1-判题中,2-通过,3-答案错误,4-运行错误,5-编译错误,6-超时,7-内存超限)',
    `score` INT(10) DEFAULT 0 COMMENT '得分',
    `runtime` INT(10) DEFAULT NULL COMMENT '运行时间(毫秒)',
    `memory_used` INT(10) DEFAULT NULL COMMENT '内存使用(KB)',
    `error_message` TEXT COMMENT '错误信息',
    `passed_cases` INT(10) DEFAULT 0 COMMENT '通过的测试用例数',
    `total_cases` INT(10) DEFAULT 0 COMMENT '总测试用例数',
    `judge_detail` TEXT COMMENT '判题详情(JSON格式)',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_level_id` (`level_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码提交记录表';

-- ----------------------------
-- 4. 用户闯关进度表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `program_progress` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '进度ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `level_id` BIGINT(20) NOT NULL COMMENT '关卡ID',
    `is_passed` INT(2) DEFAULT 0 COMMENT '是否通过(0-未通过,1-已通过)',
    `best_score` INT(10) DEFAULT 0 COMMENT '最高分数',
    `submit_count` INT(10) DEFAULT 0 COMMENT '提交次数',
    `pass_time` DATETIME DEFAULT NULL COMMENT '通过时间',
    `last_submit_time` DATETIME DEFAULT NULL COMMENT '最后提交时间',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_level` (`user_id`, `level_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_level_id` (`level_id`),
    KEY `idx_is_passed` (`is_passed`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户闯关进度表';

-- ----------------------------
-- 5. 积分排行榜表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `program_ranking` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '排行ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `total_score` INT(10) DEFAULT 0 COMMENT '总积分',
    `passed_levels` INT(10) DEFAULT 0 COMMENT '通过关卡数',
    `total_submissions` INT(10) DEFAULT 0 COMMENT '提交总数',
    `pass_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '通过率(百分比)',
    `rank_no` INT(10) DEFAULT 0 COMMENT '排名',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_rank_no` (`rank_no`),
    KEY `idx_total_score` (`total_score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分排行榜表';

-- ----------------------------
-- 初始化示例数据
-- ----------------------------

-- 插入C++示例关卡
INSERT INTO `program_level` (`level_code`, `level_name`, `description`, `language`, `difficulty`, `category`, `content`, `input_description`, `output_description`, `sample_input`, `sample_output`, `hint`, `time_limit`, `memory_limit`, `pass_score`, `sort_order`, `status`) VALUES
('CPP_001', 'Hello World', 'C++入门第一关：输出Hello World', 'C++', 1, '基础语法', '编写一个C++程序，输出"Hello World"。', '无输入', '输出一行：Hello World', '', 'Hello World', '使用cout输出', 1000, 128, 10, 1, 1),
('CPP_002', '两数之和', '计算两个整数的和', 'C++', 1, '基础语法', '输入两个整数a和b，输出它们的和。', '两个整数a和b，用空格分隔', '输出a+b的值', '3 5', '8', '使用cin输入，cout输出', 1000, 128, 20, 2, 1),
('CPP_003', '数组求和', '计算数组所有元素的和', 'C++', 2, '数组', '给定n个整数，求它们的和。', '第一行：整数n\n第二行：n个整数，用空格分隔', '输出所有整数的和', '5\n1 2 3 4 5', '15', '使用循环累加', 2000, 128, 30, 3, 1);

-- 插入Java示例关卡
INSERT INTO `program_level` (`level_code`, `level_name`, `description`, `language`, `difficulty`, `category`, `content`, `input_description`, `output_description`, `sample_input`, `sample_output`, `hint`, `time_limit`, `memory_limit`, `pass_score`, `sort_order`, `status`) VALUES
('JAVA_001', 'Hello World', 'Java入门第一关：输出Hello World', 'Java', 1, '基础语法', '编写一个Java程序，输出"Hello World"。', '无输入', '输出一行：Hello World', '', 'Hello World', '使用System.out.println输出', 1000, 128, 10, 1, 1),
('JAVA_002', '两数之和', '计算两个整数的和', 'Java', 1, '基础语法', '输入两个整数a和b，输出它们的和。', '两个整数a和b，用空格分隔', '输出a+b的值', '3 5', '8', '使用Scanner读取输入', 1000, 128, 20, 2, 1);

-- 插入Python示例关卡
INSERT INTO `program_level` (`level_code`, `level_name`, `description`, `language`, `difficulty`, `category`, `content`, `input_description`, `output_description`, `sample_input`, `sample_output`, `hint`, `time_limit`, `memory_limit`, `pass_score`, `sort_order`, `status`) VALUES
('PY_001', 'Hello World', 'Python入门第一关：输出Hello World', 'Python', 1, '基础语法', '编写一个Python程序，输出"Hello World"。', '无输入', '输出一行：Hello World', '', 'Hello World', '使用print函数', 1000, 128, 10, 1, 1),
('PY_002', '两数之和', '计算两个整数的和', 'Python', 1, '基础语法', '输入两个整数a和b，输出它们的和。', '两个整数a和b，用空格分隔', '输出a+b的值', '3 5', '8', '使用input()和split()', 1000, 128, 20, 2, 1);

-- 插入测试用例示例（针对CPP_002）
INSERT INTO `program_test_case` (`level_id`, `input`, `expected_output`, `is_sample`, `sort_order`, `status`) VALUES
(2, '3 5', '8', 1, 1, 1),
(2, '10 20', '30', 0, 2, 1),
(2, '-5 5', '0', 0, 3, 1),
(2, '100 200', '300', 0, 4, 1);
