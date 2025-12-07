-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    nick_name        VARCHAR(50) COMMENT '昵称',
    avatar           VARCHAR(255) COMMENT '头像',
    password         VARCHAR(255) NOT NULL COMMENT '密码',
    email            VARCHAR(100) COMMENT '邮箱',
    mobile           VARCHAR(20) COMMENT '手机号',
    student_no      VARCHAR(30) UNIQUE COMMENT '学号',
    status           INT       DEFAULT 1 COMMENT '状态（1正常 0停用）',
    dept_id          BIGINT COMMENT '部门ID',
    create_by        VARCHAR(50) COMMENT '创建人',
    create_time      TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    last_update_by   VARCHAR(50) COMMENT '更新人',
    last_update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag         INT       DEFAULT 0 COMMENT '删除标记（0正常 1删除）'
) COMMENT ='系统用户表';
-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role`
(
    `id`               varchar(64) NOT NULL COMMENT '编号',
    `name`             varchar(100) DEFAULT NULL COMMENT '角色名称',
    `code`             varchar(30) NOT NULL UNIQUE COMMENT '角色编码',
    `remark`           varchar(100) DEFAULT NULL COMMENT '备注',
    `create_by`        varchar(50)  DEFAULT NULL COMMENT '创建人',
    `create_time`      datetime     DEFAULT NULL COMMENT '创建时间',
    `last_update_by`   varchar(50)  DEFAULT NULL COMMENT '更新人',
    `last_update_time` datetime     DEFAULT NULL COMMENT '更新时间',
    `del_flag`         tinyint(4)   DEFAULT '0' COMMENT '是否删除 -1：已删除 0：正常',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色表';
-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role`
(
    `id`               varchar(64) NOT NULL COMMENT '编号',
    `user_id`          varchar(64) DEFAULT NULL COMMENT '用户ID',
    `role_id`          varchar(64) DEFAULT NULL COMMENT '角色ID',
    `create_by`        varchar(50) DEFAULT NULL COMMENT '创建人',
    `create_time`      datetime    DEFAULT NULL COMMENT '创建时间',
    `last_update_by`   varchar(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` datetime    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户角色关联表';


-- 创建系统日志表
CREATE TABLE IF NOT EXISTS `sys_log`
(
    `id`               bigint                                  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `module`           varchar(50) COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '日志模块',
    `request_method`   varchar(64) COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '请求方式',
    `request_params`   text COLLATE utf8mb4_unicode_ci COMMENT '请求参数',
    `response_content` mediumtext COLLATE utf8mb4_unicode_ci COMMENT '返回参数',
    `content`          varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '日志内容',
    `request_url`      varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '请求路径',
    `method`           varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '方法名',
    `ip`               varchar(45) COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT 'IP地址',
    `province`         varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '省份',
    `city`             varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '城市',
    `execution_time`   bigint                                  DEFAULT NULL COMMENT '执行时间(ms)',
    `browser`          varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '浏览器',
    `browser_version`  varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '浏览器版本',
    `os`               varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '终端系统',
    `create_by`        bigint                                  DEFAULT NULL COMMENT '创建人ID',
    `create_time`      datetime                                DEFAULT NULL COMMENT '创建时间',
    `is_deleted`       tinyint                                 DEFAULT '0' COMMENT '逻辑删除标识(1-已删除 0-未删除)',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='系统日志表';
-- 文件存储表
CREATE TABLE IF NOT EXISTS `file_storage` (
                                `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                `file_name` varchar(255) NOT NULL COMMENT '文件名称',
                                `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型',
                                `file_size` bigint(20) DEFAULT NULL COMMENT '文件大小',
                                `storage_path` varchar(500) NOT NULL COMMENT '存储路径',
                                `file_hash` varchar(64) DEFAULT NULL COMMENT '文件哈希',
                                `url` varchar(1000) DEFAULT NULL COMMENT '访问URL',
                                `uploader` varchar(100) DEFAULT NULL COMMENT '上传者',
                                `upload_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
                                `deleted` tinyint(1) DEFAULT '0' COMMENT '删除标记',
                                PRIMARY KEY (`id`),
                                KEY `idx_file_hash` (`file_hash`),
                                KEY `idx_upload_time` (`upload_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件存储表';
-- 部门表
CREATE TABLE  if not exists `sys_dept` (
                            `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '部门ID',
                            `name` varchar(50) NOT NULL COMMENT '部门名称',
                            `parent_id` bigint(20) DEFAULT 0 COMMENT '父部门ID',
                            `ancestors` varchar(500) DEFAULT '' COMMENT '祖级列表',
                            `order_num` int(4) DEFAULT 0 COMMENT '显示顺序',
                            `leader` varchar(50) DEFAULT NULL COMMENT '负责人',
                            `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
                            `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
                            `status` int(1) DEFAULT 1 COMMENT '部门状态（1正常 0停用）',
                            `description` varchar(500) DEFAULT NULL COMMENT '描述',
                            `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
                            `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `last_update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
                            `last_update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            `del_flag` int(1) DEFAULT 0 COMMENT '删除标记（0正常 1删除）',
                            PRIMARY KEY (`id`),
                            KEY `idx_parent_id` (`parent_id`),
                            KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';
-- 课程表
CREATE TABLE  if not exists `edu_course` (
                              `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '课程ID',
                              `name` varchar(100) NOT NULL COMMENT '课程名称',
                              `code` varchar(50) DEFAULT NULL COMMENT '课程编码',
                              `dept_id` bigint(20) DEFAULT NULL COMMENT '所属单位ID',
                              `leader` varchar(50) DEFAULT NULL COMMENT '负责人',
                              `image` varchar(255) DEFAULT NULL COMMENT '课程图片',
                              `course_type` varchar(20) DEFAULT NULL COMMENT '课程性质',
                              `description` text COMMENT '课程描述',
                              `status` int(1) DEFAULT 1 COMMENT '状态（1正常 0停用）',
                              `credit` decimal(3,1) DEFAULT 0.0 COMMENT '学分',
                              `hours` int(4) DEFAULT 0 COMMENT '学时',
                              `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
                              `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              `last_update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
                              `last_update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              `del_flag` int(1) DEFAULT 0 COMMENT '删除标记（0正常 1删除）',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `uk_code` (`code`),
                              KEY `idx_dept_id` (`dept_id`),
                              KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';


-- 知识点表
CREATE TABLE if not exists `edu_knowledge_point` (
                                       `id` varchar(36) NOT NULL COMMENT '主键ID',
                                       `name` varchar(255) NOT NULL COMMENT '知识点名称',
                                       `type` varchar(20) DEFAULT NULL COMMENT '知识点类型,如目录CATALOG,知识点POINT',
                                       `course_id` bigint NOT NULL COMMENT '所属课程ID',
                                       `parent_id` varchar(36) DEFAULT NULL COMMENT '父ID',
                                       `order_id` bigint DEFAULT NULL COMMENT '排序号',
                                       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
                                       `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
                                       `del_flag` tinyint DEFAULT '0' COMMENT '逻辑删除标记(0:未删除,1:已删除)',
                                       PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识点表';

-- ================================================
-- 程序设计闯关系统数据库表结构
-- ================================================

-- 程序设计关卡表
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

-- 测试用例表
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

-- 代码提交记录表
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

-- 用户闯关进度表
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

-- 积分排行榜表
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

-- 课程班级表
CREATE TABLE  if not exists `edu_class` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    `course_id` bigint(20) NOT NULL COMMENT '课程ID',
    `name` varchar(100) NOT NULL COMMENT '班级名称',
    `code` varchar(50) DEFAULT NULL COMMENT '班级编码',
    `teacher` varchar(50) DEFAULT NULL COMMENT '授课教师',
    `status` int(1) DEFAULT 1 COMMENT '状态（1正常 0停用）',
    `start_date` date DEFAULT NULL COMMENT '开班日期',
    `end_date` date DEFAULT NULL COMMENT '结课日期',
    `capacity` int(4) DEFAULT 50 COMMENT '容量',
    `enroll_count` int(4) DEFAULT 0 COMMENT '已报名人数',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` int(1) DEFAULT 0 COMMENT '删除标记（0正常 1删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_code` (`code`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程班级表';

-- 班级学生关联表
CREATE TABLE  if not exists `edu_class_student` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `class_id` bigint(20) NOT NULL COMMENT '班级ID',
    `course_id` bigint(20) NOT NULL COMMENT '课程ID',
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
    `create_time` timestamp DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
    `last_update_time` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` int(1) DEFAULT 0 COMMENT '删除标记（0正常 1删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_user` (`class_id`, `user_id`),
    UNIQUE KEY `uk_course_user` (`course_id`, `user_id`),
    KEY `idx_class_id` (`class_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级学生关联表';
-- 班级学生关卡成绩表
CREATE TABLE  if not exists `edu_class_student_score` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `class_id` bigint(20) NOT NULL COMMENT '班级ID',
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `level_id` bigint(20) NOT NULL COMMENT '关卡ID',
    `best_score` int(10) DEFAULT 0 COMMENT '最高分',
    `avg_score` decimal(5,2) DEFAULT 0 COMMENT '平均分',
    `submit_count` int(10) DEFAULT 0 COMMENT '提交次数',
    `final_score` int(10) DEFAULT 0 COMMENT '合并后的最终成绩',
    `last_submit_time` datetime DEFAULT NULL COMMENT '最后提交时间',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `last_update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_user_level` (`class_id`, `user_id`, `level_id`),
    KEY `idx_class_id` (`class_id`),
    KEY `idx_level_id` (`level_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级学生关卡成绩表';
