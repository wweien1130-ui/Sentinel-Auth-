# 企业权限管理系统ER图文档

## 1. 系统概述

本系统是一个基于RBAC（基于角色的访问控制）模型的企业权限管理系统，支持多端访问（管理后台、企业端、员工端）。系统采用微服务架构，通过API网关统一管理不同客户端的访问。

## 2. 核心ER图

### 2.1 完整系统ER图

```mermaid
erDiagram
    %% 组织架构模块
    ORGANIZATION ||--o{ DEPARTMENT : "包含"
    DEPARTMENT ||--o{ DEPARTMENT : "父子关系" 
    DEPARTMENT ||--|| USER : "属于"
    POSITION ||--|| USER : "担任"
    
    %% 权限管理模块
    USER ||--o{ USER_ROLE : "拥有"
    ROLE ||--o{ USER_ROLE : "被分配"
    ROLE ||--o{ ROLE_PERMISSION : "拥有"
    PERMISSION ||--o{ ROLE_PERMISSION : "被关联"
    
    %% 系统管理模块
    ADMIN ||--o{ OPERATION_LOG : "操作"
    ADMIN ||--o{ SECURITY_LOG : "安全操作"
    USER ||--o{ SYSTEM_LOG : "系统操作"
    
    %% 系统配置模块
    SYSTEM_SETTING ||--o{ BACKUP_RECORD : "备份配置"
    
    %% 实体定义
    ORGANIZATION {
        bigint org_id PK "组织ID"
        varchar org_name "组织名称"
        varchar org_code "组织编码"
        bigint parent_org_id "父组织ID"
        datetime create_time "创建时间"
    }
    
    DEPARTMENT {
        bigint dept_id PK "部门ID"
        bigint org_id FK "所属组织ID"
        varchar dept_name "部门名称"
        varchar dept_code "部门编码"
        bigint parent_dept_id "父部门ID"
        integer dept_level "部门层级"
        integer order_num "排序号"
        varchar description "部门描述"
        bigint leader_id "负责人ID"
        varchar contact_info "联系方式"
        integer status "状态"
        datetime create_time "创建时间"
    }
    
    POSITION {
        bigint position_id PK "职位ID"
        varchar position_name "职位名称"
        varchar position_code "职位编码"
        varchar level "职级"
        datetime create_time "创建时间"
    }
    
    USER {
        bigint user_id PK "用户ID"
        varchar username "用户名"
        varchar password "密码"
        varchar email "邮箱"
        varchar phone "手机号"
        varchar real_name "真实姓名"
        varchar avatar "头像URL"
        varchar gender "性别"
        date birth_date "出生日期"
        bigint dept_id FK "部门ID"
        bigint position_id FK "职位ID"
        integer status "状态"
        datetime create_time "创建时间"
    }
    
    ROLE {
        bigint role_id PK "角色ID"
        varchar role_name "角色名称"
        varchar role_code "角色编码"
        varchar description "角色描述"
        integer status "状态"
        datetime create_time "创建时间"
    }
    
    PERMISSION {
        bigint permission_id PK "权限ID"
        varchar function_name "系统功能名称"
        varchar permission_name "权限名称"
        varchar permission_code "权限编码"
        varchar type "权限类型"
        bigint parent_id "父权限ID"
        integer level "权限级别"
        datetime create_time "创建时间"
    }
    
    USER_ROLE {
        bigint id PK "关联ID"
        bigint user_id FK "用户ID"
        bigint role_id FK "角色ID"
        bigint assigned_by "分配人ID"
        datetime assigned_time "分配时间"
    }
    
    ROLE_PERMISSION {
        bigint id PK "关联ID"
        bigint role_id FK "角色ID"
        bigint permission_id FK "权限ID"
        bigint assigned_by "分配人ID"
        datetime assigned_time "分配时间"
    }
    
    ADMIN {
        bigint admin_id PK "管理员ID"
        varchar username "用户名"
        varchar password "密码"
        varchar real_name "姓名"
        varchar gender "性别"
        varchar phone "手机号"
        varchar avatar "头像URL"
        integer status "状态"
        datetime create_time "创建时间"
    }
    
    OPERATION_LOG {
        bigint log_id PK "日志ID"
        bigint admin_id FK "管理员ID"
        varchar operator "操作人"
        varchar operation_type "操作类型"
        varchar module "操作模块"
        varchar content "操作内容"
        varchar ip_address "IP地址"
        datetime operation_time "操作时间"
        varchar result "操作结果"
    }
    
    SECURITY_LOG {
        bigint log_id PK "安全日志ID"
        varchar action_type "操作类型"
        datetime action_time "操作时间"
        varchar description "操作描述"
        varchar ip_address "IP地址"
        varchar device_info "设备信息"
        varchar result "操作结果"
        varchar failure_reason "失败原因"
        bigint admin_id FK "操作人ID"
    }
    
    SYSTEM_LOG {
        bigint log_id PK "系统日志ID"
        varchar log_type "日志类型"
        varchar content "日志内容"
        varchar ip_address "IP地址"
        bigint user_id FK "用户ID"
        datetime create_time "创建时间"
    }
    
    SYSTEM_SETTING {
        bigint setting_id PK "设置ID"
        varchar setting_key "设置键"
        varchar setting_value "设置值"
        varchar description "描述"
        datetime update_time "更新时间"
    }
    
    BACKUP_RECORD {
        bigint backup_id PK "备份ID"
        varchar backup_name "备份名称"
        varchar backup_path "备份路径"
        varchar backup_type "备份类型"
        datetime backup_time "备份时间"
        bigint admin_id FK "操作人ID"
        varchar status "状态"
    }
```

## 3. 员工端ER图

### 3.1 员工端功能ER图

```mermaid
erDiagram
    %% 核心实体（已存在）
    USERS ||--o{ USER_ROLES : "拥有"
    USERS ||--|| DEPARTMENTS : "属于"
    USERS ||--|| POSITIONS : "担任"
    
    %% 员工端新增功能实体
    USERS ||--o{ ATTENDANCE_RECORD : "考勤"
    USERS ||--o{ LEAVE_APPLICATION : "请假"
    USERS ||--o{ SALARY_SLIP : "工资"
    
    %% 实体定义
    USERS {
        bigint user_id PK "用户ID"
        varchar username "用户名"
        varchar real_name "真实姓名"
        bigint dept_id FK "部门ID"
        bigint position_id FK "职位ID"
        integer status "状态"
    }
    
    DEPARTMENTS {
        bigint dept_id PK "部门ID"
        varchar dept_name "部门名称"
    }
    
    POSITIONS {
        bigint position_id PK "职位ID"
        varchar position_name "职位名称"
    }
    
    ATTENDANCE_RECORD {
        bigint record_id PK "考勤ID"
        bigint user_id FK "用户ID"
        date work_date "工作日期"
        time check_in_time "上班打卡"
        time check_out_time "下班打卡"
        varchar status "考勤状态"
    }
    
    LEAVE_APPLICATION {
        bigint application_id PK "申请ID"
        bigint user_id FK "用户ID"
        varchar leave_type "请假类型"
        date start_date "开始日期"
        date end_date "结束日期"
        varchar reason "请假原因"
        varchar status "审批状态"
    }
    
    SALARY_SLIP {
        bigint slip_id PK "工资条ID"
        bigint user_id FK "用户ID"
        date salary_month "工资月份"
        decimal base_salary "基本工资"
        decimal bonus "奖金"
        decimal total "实发工资"
    }
```

## 4. 企业端ER图

### 4.1 企业端功能ER图

```mermaid
erDiagram
    %% 核心实体（已存在）
    ORGANIZATION ||--o{ DEPARTMENTS : "包含"
    DEPARTMENTS ||--o{ USERS : "拥有员工"
    
    %% 企业端新增功能实体
    ORGANIZATION ||--o{ COMPANY_SETTINGS : "配置"
    ORGANIZATION ||--o{ ATTENDANCE_RULE : "考勤规则"
    ORGANIZATION ||--o{ SALARY_TEMPLATE : "工资模板"
    
    %% 实体定义
    ORGANIZATION {
        bigint org_id PK "组织ID"
        varchar org_name "组织名称"
    }
    
    DEPARTMENTS {
        bigint dept_id PK "部门ID"
        bigint org_id FK "组织ID"
        varchar dept_name "部门名称"
    }
    
    USERS {
        bigint user_id PK "用户ID"
        bigint dept_id FK "部门ID"
        varchar real_name "真实姓名"
        integer status "状态"
    }
    
    COMPANY_SETTINGS {
        bigint setting_id PK "设置ID"
        bigint org_id FK "组织ID"
        varchar setting_key "设置键"
        varchar setting_value "设置值"
        varchar description "描述"
    }
    
    ATTENDANCE_RULE {
        bigint rule_id PK "规则ID"
        bigint org_id FK "组织ID"
        time work_start_time "上班时间"
        time work_end_time "下班时间"
        integer late_tolerance "迟到容忍分钟"
    }
    
    SALARY_TEMPLATE {
        bigint template_id PK "模板ID"
        bigint org_id FK "组织ID"
        varchar position_level "职级"
        decimal base_salary "基本工资"
        decimal allowance "津贴"
    }
```

## 5. 详细字段说明

### 5.1 核心表字段说明

#### USERS表（用户表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| user_id | BIGINT | 用户ID | 主键，自增 |
| username | VARCHAR(50) | 用户名 | 唯一，非空 |
| password | VARCHAR(100) | 密码 | 非空 |
| email | VARCHAR(100) | 邮箱 | 可选 |
| phone | VARCHAR(20) | 手机号 | 可选 |
| real_name | VARCHAR(50) | 真实姓名 | 非空 |
| avatar | VARCHAR(200) | 头像URL | 可选 |
| gender | VARCHAR(10) | 性别 | 可选 |
| birth_date | DATE | 出生日期 | 可选 |
| dept_id | BIGINT | 部门ID | 外键 |
| position_id | BIGINT | 职位ID | 外键 |
| status | INTEGER | 状态 | 0-禁用，1-启用 |
| create_time | DATETIME | 创建时间 | 默认当前时间 |

#### ROLES表（角色表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| role_id | BIGINT | 角色ID | 主键，自增 |
| role_name | VARCHAR(50) | 角色名称 | 非空 |
| role_code | VARCHAR(50) | 角色编码 | 唯一，非空 |
| description | VARCHAR(200) | 角色描述 | 可选 |
| status | INTEGER | 状态 | 0-禁用，1-启用 |
| create_time | DATETIME | 创建时间 | 默认当前时间 |

#### PERMISSIONS表（权限表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| permission_id | BIGINT | 权限ID | 主键，自增 |
| function_name | VARCHAR(100) | 系统功能名称 | 非空 |
| permission_name | VARCHAR(50) | 权限名称 | 非空 |
| permission_code | VARCHAR(50) | 权限编码 | 唯一，非空 |
| type | VARCHAR(20) | 权限类型 | MENU,BUTTON,API |
| parent_id | BIGINT | 父权限ID | 外键，可选 |
| level | INTEGER | 权限级别 | 1-系统级，2-模块级，3-操作级 |
| create_time | DATETIME | 创建时间 | 默认当前时间 |

### 5.2 员工端新增表字段说明

#### ATTENDANCE_RECORD表（考勤记录表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| record_id | BIGINT | 考勤ID | 主键，自增 |
| user_id | BIGINT | 用户ID | 外键，非空 |
| work_date | DATE | 工作日期 | 非空 |
| check_in_time | TIME | 上班打卡时间 | 可选 |
| check_out_time | TIME | 下班打卡时间 | 可选 |
| status | VARCHAR(20) | 考勤状态 | 正常/迟到/早退/缺勤 |

#### LEAVE_APPLICATION表（请假申请表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| application_id | BIGINT | 申请ID | 主键，自增 |
| user_id | BIGINT | 用户ID | 外键，非空 |
| leave_type | VARCHAR(20) | 请假类型 | 事假/病假/年假/调休 |
| start_date | DATE | 开始日期 | 非空 |
| end_date | DATE | 结束日期 | 非空 |
| reason | TEXT | 请假原因 | 可选 |
| status | VARCHAR(20) | 审批状态 | 待审批/已批准/已拒绝 |

#### SALARY_SLIP表（工资条表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| slip_id | BIGINT | 工资条ID | 主键，自增 |
| user_id | BIGINT | 用户ID | 外键，非空 |
| salary_month | DATE | 工资月份 | 非空 |
| base_salary | DECIMAL(10,2) | 基本工资 | 非空 |
| bonus | DECIMAL(10,2) | 奖金 | 可选 |
| total | DECIMAL(10,2) | 实发工资 | 非空 |

### 5.3 企业端新增表字段说明

#### COMPANY_SETTINGS表（企业设置表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| setting_id | BIGINT | 设置ID | 主键，自增 |
| org_id | BIGINT | 组织ID | 外键，非空 |
| setting_key | VARCHAR(50) | 设置键 | 非空 |
| setting_value | TEXT | 设置值 | 可选 |
| description | VARCHAR(200) | 描述 | 可选 |

#### ATTENDANCE_RULE表（考勤规则表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| rule_id | BIGINT | 规则ID | 主键，自增 |
| org_id | BIGINT | 组织ID | 外键，非空 |
| work_start_time | TIME | 上班时间 | 默认09:00:00 |
| work_end_time | TIME | 下班时间 | 默认18:00:00 |
| late_tolerance | INTEGER | 迟到容忍分钟 | 默认10分钟 |

#### SALARY_TEMPLATE表（工资模板表）
| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| template_id | BIGINT | 模板ID | 主键，自增 |
| org_id | BIGINT | 组织ID | 外键，非空 |
| position_level | VARCHAR(20) | 职级 | 非空 |
| base_salary | DECIMAL(10,2) | 基本工资 | 非空 |
| allowance | DECIMAL(10,2) | 津贴 | 可选 |

## 6. 关系基数说明

### 6.1 一对一关系（1:1）
- **DEPARTMENT ↔ USER**：一个部门有且只有一个负责人，一个用户只能是一个部门的负责人
- **POSITION ↔ USER**：一个职位可以被多个用户担任，但一个用户只能担任一个职位

### 6.2 一对多关系（1:N）
- **ORGANIZATION → DEPARTMENT**：一个组织包含多个部门，一个部门只属于一个组织
- **DEPARTMENT → DEPARTMENT**：一个部门可以有多个子部门，一个子部门只有一个父部门
- **DEPARTMENT → USER**：一个部门有多个用户，一个用户只属于一个部门
- **ADMIN → OPERATION_LOG**：一个管理员有多个操作日志，一个操作日志只属于一个管理员

### 6.3 多对多关系（M:N）
- **USER ↔ ROLE**：通过USER_ROLE关联表实现
- **ROLE ↔ PERMISSION**：通过ROLE_PERMISSION关联表实现

## 7. 业务规则说明

### 7.1 权限控制规则
- 基于RBAC模型，实现用户-角色-权限的三层权限控制
- 支持菜单级、按钮级、API级的细粒度权限控制
- 支持数据权限控制，不同角色只能访问特定范围的数据

### 7.2 考勤业务规则
- 支持灵活的考勤时间设置
- 自动计算迟到、早退、缺勤状态
- 支持请假审批流程

### 7.3 工资计算规则
- 基于职位级别设置基本工资标准
- 支持奖金、津贴等附加项计算
- 自动生成月度工资条

## 8. 数据库设计原则

### 8.1 规范化设计
- 符合第三范式（3NF）
- 消除数据冗余
- 保证数据一致性

### 8.2 性能优化
- 合理使用索引
- 分区表设计
- 读写分离策略

### 8.3 安全性设计
- 敏感数据加密存储
- 完善的权限控制
- 操作日志记录

---

*本文档最后更新日期：2026-04-03*