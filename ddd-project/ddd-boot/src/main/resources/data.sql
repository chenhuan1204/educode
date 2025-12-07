-- 初始化脚本：只在表为空时插入数据

-- 初始化角色表（如果表为空）
INSERT INTO `sys_role` (`id`, `name`, `code`, `remark`, `create_by`, `create_time`, `last_update_by`,
                        `last_update_time`, `del_flag`)
SELECT '1',
       'admin',
       'ADMIN',
       '系统管理员',
       'system',
       NOW(),
       'system',
       NOW(),
       0
FROM (SELECT COUNT(*) as count FROM `sys_role`) as t
WHERE t.count = 0;

INSERT INTO `sys_role` (`id`, `name`, `code`, `remark`, `create_by`, `create_time`, `last_update_by`,
                        `last_update_time`, `del_flag`)
SELECT '2',
       'user',
       'USER',
       '普通用户',
       'system',
       NOW(),
       'system',
       NOW(),
       0
FROM (SELECT COUNT(*) as count FROM `sys_role`) as t
WHERE t.count = 0;

INSERT INTO `sys_role` (`id`, `name`, `code`, `remark`, `create_by`, `create_time`, `last_update_by`,
                        `last_update_time`, `del_flag`)
SELECT '3',
       'operator',
       'OPEARATOR',
       '操作员',
       'system',
       NOW(),
       'system',
       NOW(),
       0
FROM (SELECT COUNT(*) as count FROM `sys_role`) as t
WHERE t.count = 0;

-- 初始化用户角色关联（如果表为空）
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_by`, `create_time`, `last_update_by`,
                             `last_update_time`)
SELECT '1', '1', '1', 'system', NOW(), 'system', NOW()
FROM (SELECT COUNT(*) as count FROM `sys_user_role`) as t
WHERE t.count = 0;


-- 插入测试日志数据
INSERT INTO `sys_log` (`module`, `request_method`, `request_params`, `response_content`, `content`,
                       `request_url`, `method`, `ip`, `province`, `city`, `execution_time`,
                       `browser`, `browser_version`, `os`, `create_by`, `create_time`, `is_deleted`)
VALUES ('用户管理', 'POST', '{"name":"张三","email":"zhangsan@example.com","mobile":"13800138001"}',
        '{"code":200,"message":"用户创建成功","data":1}', '新增用户',
        '/api/users', 'com.workorder.controller.UserController.createUser', '192.168.1.100', '北京市', '北京市', 156,
        'Chrome', '98.0.4758.102', 'Windows', 1, '2024-01-15 10:30:25', 0),

       ('角色管理', 'POST', '{"name":"管理员","code":"admin","remark":"系统管理员"}',
        '{"code":200,"message":"角色创建成功","data":1}', '新增角色',
        '/api/roles', 'com.workorder.controller.RoleController.createRole', '192.168.1.101', '上海市', '上海市', 89,
        'Firefox', '97.0.1', 'Windows', 1, '2024-01-15 11:15:42', 0),

       ('用户管理', 'GET', '{"pageNum":1,"pageSize":10,"name":"","status":1}',
        '{"code":200,"message":"success","data":{"records":[...],"total":25}}', '查询用户列表',
        '/api/users', 'com.workorder.controller.UserController.getUserList', '192.168.1.102', '广东省', '深圳市', 45,
        'Safari', '15.3', 'Mac OS', 1, '2024-01-15 14:20:18', 0),

       ('权限管理', 'PUT', '{"id":1,"name":"超级管理员","permissions":["*"]}', '{"code":200,"message":"权限更新成功"}',
        '更新权限',
        '/api/permissions/1', 'com.workorder.controller.PermissionController.updatePermission', '192.168.1.103',
        '浙江省', '杭州市', 120,
        'Chrome', '99.0.4844.51', 'Windows', 1, '2024-01-15 16:45:33', 0),

       ('日志管理', 'DELETE', '{"id":10}', '{"code":200,"message":"日志删除成功"}', '删除日志',
        '/api/logs/10', 'com.workorder.controller.LogController.deleteLog', '192.168.1.104', '江苏省', '南京市', 67,
        'Edge', '99.0.1150.30', 'Windows', 1, '2024-01-15 17:30:15', 0),

       ('部门管理', 'POST', '{"name":"技术部","parentId":0,"leader":"李四"}',
        '{"code":200,"message":"部门创建成功","data":5}', '新增部门',
        '/api/departments', 'com.workorder.controller.DepartmentController.createDepartment', '192.168.1.105', '四川省',
        '成都市', 95,
        'Chrome', '98.0.4758.102', 'Linux', 1, '2024-01-16 09:10:28', 0),

       ('用户管理', 'PUT', '{"id":2,"name":"李四","email":"lisi@example.com","status":1}',
        '{"code":200,"message":"用户更新成功"}', '更新用户信息',
        '/api/users/2', 'com.workorder.controller.UserController.updateUser', '192.168.1.106', '湖北省', '武汉市', 78,
        'Chrome', '99.0.4844.51', 'Windows', 1, '2024-01-16 10:25:47', 0),

       ('系统监控', 'GET', '{}', '{"code":200,"message":"success","data":{"cpu":45.2,"memory":67.8,"disk":82.1}}',
        '获取系统监控信息',
        '/api/monitor/system', 'com.workorder.controller.MonitorController.getSystemInfo', '192.168.1.107', '陕西省',
        '西安市', 34,
        'Firefox', '97.0.1', 'Windows', 1, '2024-01-16 11:40:12', 0);