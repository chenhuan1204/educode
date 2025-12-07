-- 知识目录表
CREATE TABLE `edu_knowledge_catalog` (
  `id` varchar(36) NOT NULL COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '目录名称',
  `course_id` bigint NOT NULL COMMENT '所属课程ID',
  `parent_id` varchar(36) DEFAULT NULL COMMENT '父级目录ID',
  `order_id` bigint DEFAULT NULL COMMENT '排序号',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `last_update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `last_update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` int DEFAULT '0' COMMENT '删除标记（0正常 1删除）',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_name` (`name`) COMMENT '用于名称模糊查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识目录表';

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
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_name` (`name`) COMMENT '用于名称模糊查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识点表';