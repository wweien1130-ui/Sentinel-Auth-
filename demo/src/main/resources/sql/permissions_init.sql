-- =====================================================
-- 权限表数据初始化脚本
-- 与现有表结构完全匹配
-- =====================================================

-- 字段顺序: id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at

-- ==================== 一、用户管理 ====================
-- 用户管理父级 (parent_id=0)
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(1, '用户管理', 'USER_MANAGE', 'USER_MANAGE', 'MENU', 0, 1, NULL, NULL, 'User', 1, 1, NULL, NULL, NOW(), NOW());

-- 用户管理按钮权限 (parent_id=1)
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(101, '用户列表', 'USER_LIST', 'USER_LIST', 'MENU', 1, 2, '/user/list', 'user/index', 'List', 0, 1, NULL, NULL, NOW(), NOW()),
(102, '角色管理', 'ROLE_MANAGE', 'ROLE_MANAGE', 'MENU', 1, 2, '/user/role', 'role/index', 'UserFilled', 1, 1, NULL, NULL, NOW(), NOW()),
(103, '权限设置', 'PERMISSION_MANAGE', 'PERMISSION_MANAGE', 'MENU', 1, 2, '/user/permission-manage', 'permission/index', 'Key', 2, 1, NULL, NULL, NOW(), NOW()),
(112, '新增', 'user:add', 'user:add', 'BUTTON', 1, 3, NULL, NULL, 'Plus', 1, 1, NULL, NULL, NOW(), NOW()),
(113, '修改', 'user:edit', 'user:edit', 'BUTTON', 1, 3, NULL, NULL, 'Edit', 2, 1, NULL, NULL, NOW(), NOW()),
(114, '删除', 'user:delete', 'user:delete', 'BUTTON', 1, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW()),
(115, '批量删除', 'user:batchDelete', 'user:batchDelete', 'BUTTON', 1, 3, NULL, NULL, 'Delete', 4, 1, NULL, NULL, NOW(), NOW()),
(116, '分配角色', 'user:assignRoles', 'user:assignRoles', 'BUTTON', 1, 3, NULL, NULL, 'UserFilled', 5, 1, NULL, NULL, NOW(), NOW());

-- ==================== 二、角色管理 ====================
-- 角色管理父级 (parent_id=0)
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(12, '角色管理', 'ROLE_MANAGE', 'ROLE_MANAGE', 'MENU', 0, 1, NULL, NULL, 'UserGroup', 1, 1, NULL, NULL, NOW(), NOW());

-- 角色管理按钮权限 (parent_id=12)
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(121, '查看', 'role:view', 'role:view', 'BUTTON', 12, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(122, '新增', 'role:add', 'role:add', 'BUTTON', 12, 3, NULL, NULL, 'Plus', 1, 1, NULL, NULL, NOW(), NOW()),
(123, '修改', 'role:edit', 'role:edit', 'BUTTON', 12, 3, NULL, NULL, 'Edit', 2, 1, NULL, NULL, NOW(), NOW()),
(124, '删除', 'role:delete', 'role:delete', 'BUTTON', 12, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW()),
(125, '批量删除', 'role:batchDelete', 'role:batchDelete', 'BUTTON', 12, 3, NULL, NULL, 'Delete', 4, 1, NULL, NULL, NOW(), NOW()),
(126, '分配权限', 'role:assignPermissions', 'role:assignPermissions', 'BUTTON', 12, 3, NULL, NULL, 'Key', 5, 1, NULL, NULL, NOW(), NOW());

-- ==================== 三、权限管理（补充） ====================
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(131, '修改', 'permission:edit', 'permission:edit', 'BUTTON', 3, 3, NULL, NULL, 'Edit', 2, 1, NULL, NULL, NOW(), NOW()),
(132, '删除', 'permission:delete', 'permission:delete', 'BUTTON', 3, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW()),
(133, '批量删除', 'permission:batchDelete', 'permission:batchDelete', 'BUTTON', 3, 3, NULL, NULL, 'Delete', 4, 1, NULL, NULL, NOW(), NOW());

-- ==================== 四、组织管理 ====================
-- 4.1 组织管理父级
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(20, '组织管理', 'ORG_MANAGE', 'ORG_MANAGE', 'MENU', 0, 1, NULL, NULL, 'Organization', 20, 1, NULL, NULL, NOW(), NOW());

-- 4.2 组织架构
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(201, '组织架构', 'ORG_ORG', 'ORG_ORG', 'MENU', 20, 2, '/org/organization', 'organization/index', 'Tree', 1, 1, NULL, NULL, NOW(), NOW()),
(20101, '查看', 'org:view', 'org:view', 'BUTTON', 201, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(20102, '新增', 'org:add', 'org:add', 'BUTTON', 201, 3, NULL, NULL, 'Plus', 1, 1, NULL, NULL, NOW(), NOW()),
(20103, '修改', 'org:edit', 'org:edit', 'BUTTON', 201, 3, NULL, NULL, 'Edit', 2, 1, NULL, NULL, NOW(), NOW()),
(20104, '删除', 'org:delete', 'org:delete', 'BUTTON', 201, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW());

-- 4.3 部门管理
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(202, '部门管理', 'ORG_DEPT', 'ORG_DEPT', 'MENU', 20, 2, '/org/department', 'department/index', 'Office', 2, 1, NULL, NULL, NOW(), NOW()),
(20201, '查看', 'dept:view', 'dept:view', 'BUTTON', 202, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(20202, '新增', 'dept:add', 'dept:add', 'BUTTON', 202, 3, NULL, NULL, 'Plus', 1, 1, NULL, NULL, NOW(), NOW()),
(20203, '修改', 'dept:edit', 'dept:edit', 'BUTTON', 202, 3, NULL, NULL, 'Edit', 2, 1, NULL, NULL, NOW(), NOW()),
(20204, '删除', 'dept:delete', 'dept:delete', 'BUTTON', 202, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW()),
(20205, '批量删除', 'dept:batchDelete', 'dept:batchDelete', 'BUTTON', 202, 3, NULL, NULL, 'Delete', 4, 1, NULL, NULL, NOW(), NOW());

-- 4.4 职位管理
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(203, '职位管理', 'ORG_POSITION', 'ORG_POSITION', 'MENU', 20, 2, '/org/position', 'position/index', 'Briefcase', 3, 1, NULL, NULL, NOW(), NOW()),
(20301, '查看', 'position:view', 'position:view', 'BUTTON', 203, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(20302, '新增', 'position:add', 'position:add', 'BUTTON', 203, 3, NULL, NULL, 'Plus', 1, 1, NULL, NULL, NOW(), NOW()),
(20303, '修改', 'position:edit', 'position:edit', 'BUTTON', 203, 3, NULL, NULL, 'Edit', 2, 1, NULL, NULL, NOW(), NOW()),
(20304, '删除', 'position:delete', 'position:delete', 'BUTTON', 203, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW()),
(20305, '批量删除', 'position:batchDelete', 'position:batchDelete', 'BUTTON', 203, 3, NULL, NULL, 'Delete', 4, 1, NULL, NULL, NOW(), NOW());

-- ==================== 五、管理员信息 ====================
-- 5.1 管理员信息父级
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(30, '管理员信息', 'ADMIN_INFO', 'ADMIN_INFO', 'MENU', 0, 1, NULL, NULL, 'Admin', 30, 1, NULL, NULL, NOW(), NOW());

-- 5.2 操作日志
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(31, '操作日志', 'ADMIN_LOG', 'ADMIN_LOG', 'MENU', 30, 2, '/admin/log', 'log/index', 'Document', 1, 1, NULL, NULL, NOW(), NOW()),
(311, '查看', 'log:view', 'log:view', 'BUTTON', 31, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(312, '删除', 'log:delete', 'log:delete', 'BUTTON', 31, 3, NULL, NULL, 'Delete', 1, 1, NULL, NULL, NOW(), NOW()),
(313, '批量删除', 'log:batchDelete', 'log:batchDelete', 'BUTTON', 31, 3, NULL, NULL, 'Delete', 2, 1, NULL, NULL, NOW(), NOW()),
(314, '清空全部', 'log:clearAll', 'log:clearAll', 'BUTTON', 31, 3, NULL, NULL, 'DeleteFilled', 3, 1, NULL, NULL, NOW(), NOW()),
(315, '导出', 'log:export', 'log:export', 'BUTTON', 31, 3, NULL, NULL, 'Download', 4, 1, NULL, NULL, NOW(), NOW());

-- 5.3 安全设置
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(32, '安全设置', 'ADMIN_SECURITY', 'ADMIN_SECURITY', 'MENU', 30, 2, '/admin/security', 'security/index', 'Lock', 2, 1, NULL, NULL, NOW(), NOW()),
(321, '查看', 'security:view', 'security:view', 'BUTTON', 32, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(322, '修改密码', 'security:changePassword', 'security:changePassword', 'BUTTON', 32, 3, NULL, NULL, 'Edit', 1, 1, NULL, NULL, NOW(), NOW()),
(323, '强制登出', 'security:forceLogout', 'security:forceLogout', 'BUTTON', 32, 3, NULL, NULL, 'SwitchButton', 2, 1, NULL, NULL, NOW(), NOW());

-- ==================== 六、系统设置 ====================
-- 6.1 系统设置父级
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(40, '系统设置', 'SYSTEM_SETTINGS', 'SYSTEM_SETTINGS', 'MENU', 0, 1, NULL, NULL, 'Setting', 40, 1, NULL, NULL, NOW(), NOW());

-- 6.2 基础设置
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(41, '基础设置', 'SYSTEM_BASIC', 'SYSTEM_BASIC', 'MENU', 40, 2, '/system/basic', 'system/basic', 'Tools', 1, 1, NULL, NULL, NOW(), NOW()),
(411, '查看', 'system:view', 'system:view', 'BUTTON', 41, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(412, '保存设置', 'system:edit', 'system:edit', 'BUTTON', 41, 3, NULL, NULL, 'Check', 1, 1, NULL, NULL, NOW(), NOW());

-- 6.3 数据备份
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(42, '数据备份', 'SYSTEM_BACKUP', 'SYSTEM_BACKUP', 'MENU', 40, 2, '/system/backup', 'system/backup', 'FolderOpened', 2, 1, NULL, NULL, NOW(), NOW()),
(421, '查看', 'backup:view', 'backup:view', 'BUTTON', 42, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(422, '创建备份', 'backup:add', 'backup:add', 'BUTTON', 42, 3, NULL, NULL, 'Plus', 1, 1, NULL, NULL, NOW(), NOW()),
(423, '保存设置', 'backup:edit', 'backup:edit', 'BUTTON', 42, 3, NULL, NULL, 'Check', 2, 1, NULL, NULL, NOW(), NOW()),
(424, '删除备份', 'backup:delete', 'backup:delete', 'BUTTON', 42, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW());

-- 6.4 系统日志
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(43, '系统日志', 'SYSTEM_LOG', 'SYSTEM_LOG', 'MENU', 40, 2, '/system/log', 'system/log', 'List', 3, 1, NULL, NULL, NOW(), NOW()),
(431, '查看', 'syslog:view', 'syslog:view', 'BUTTON', 43, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW()),
(432, '搜索', 'syslog:search', 'syslog:search', 'BUTTON', 43, 3, NULL, NULL, 'Search', 1, 1, NULL, NULL, NOW(), NOW()),
(433, '导出', 'syslog:export', 'syslog:export', 'BUTTON', 43, 3, NULL, NULL, 'Download', 2, 1, NULL, NULL, NOW(), NOW()),
(434, '清空', 'syslog:delete', 'syslog:delete', 'BUTTON', 43, 3, NULL, NULL, 'Delete', 3, 1, NULL, NULL, NOW(), NOW());

-- ==================== 七、数据统计 ====================
-- 7.1 数据统计父级
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(50, '数据统计', 'STATISTICS', 'STATISTICS', 'MENU', 0, 1, NULL, NULL, 'DataAnalysis', 50, 1, NULL, NULL, NOW(), NOW());

-- 7.2 企业统计
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(51, '企业统计', 'STATS_ENTERPRISE', 'STATS_ENTERPRISE', 'MENU', 50, 2, '/statistics/enterprise', 'statistics/enterprise', 'DataLine', 1, 1, NULL, NULL, NOW(), NOW()),
(511, '查看', 'stats:view', 'stats:view', 'BUTTON', 51, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW());

-- 7.3 考勤统计
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(52, '考勤统计', 'STATS_ATTENDANCE', 'STATS_ATTENDANCE', 'MENU', 50, 2, '/statistics/attendance', 'statistics/attendance', 'Calendar', 2, 1, NULL, NULL, NOW(), NOW()),
(521, '查看', 'attendance:view', 'attendance:view', 'BUTTON', 52, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW());

-- 7.4 薪资统计
INSERT INTO permissions (id, label, name, code, type, parent_id, level, path, component, icon, order_num, status, created_by, updated_by, created_at, updated_at) VALUES
(53, '薪资统计', 'STATS_SALARY', 'STATS_SALARY', 'MENU', 50, 2, '/statistics/salary', 'statistics/salary', 'Money', 3, 1, NULL, NULL, NOW(), NOW()),
(531, '查看', 'salary:view', 'salary:view', 'BUTTON', 53, 3, NULL, NULL, 'View', 0, 1, NULL, NULL, NOW(), NOW());