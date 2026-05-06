# MYAPI

企业权限管理系统

**接口文档**: http://127.0.0.1:8081/myAPI/doc.html

## 项目介绍

MYAPI 是一个基于 Spring Boot + Vue 3 的企业级权限管理系统，采用 RBAC（基于角色的访问控制）模型，实现了多端分离的企业应用架构。

### 核心特性

- **多端应用架构**：管理后台、企业端、员工端三端分离
- **RBAC 权限模型**：灵活的基于角色的权限管理
- **完整组织架构**：支持组织、部门、职位层级管理
- **业务功能完善**：考勤、请假、薪资管理等企业核心功能
- **安全认证体系**：Sa-Token 认证 + Redis Session 分布式管理
- **日志审计追踪**：操作日志、安全日志、系统日志全方位记录
- **数据备份机制**：支持系统数据备份与恢复

## 技术栈

### 后端

- **框架**：Spring Boot 2.7.18
- **语言**：Java 17
- **ORM**：MyBatis-Plus 3.5.3.1
- **数据库**：MySQL
- **缓存**：Redis Sentinel 集群
- **连接池**：Druid
- **认证**：Sa-Token
- **文档**：Knife4j
- **分页**：PageHelper

### 前端

- **框架**：Vue 3 + TypeScript
- **构建工具**：Vite
- **UI 库**：Element Plus
- **状态管理**：Pinia
- **路由**：Vue Router

## 项目结构

```
myapi/
├── demo/                           # 后端项目（Spring Boot）
│   └── src/main/java/com/example/demo/
│       ├── Controller/             # 控制器层
│       │   ├── AdminController.java
│       │   ├── LoginController.java
│       │   ├── UsersController.java
│       │   ├── RolesController.java
│       │   ├── PermissionsController.java
│       │   ├── OrganizationController.java
│       │   ├── DepartmentsController.java
│       │   ├── PositionsController.java
│       │   ├── C_*.java            # 企业端控制器
│       │   └── E_*.java            # 员工端控制器
│       ├── Service/                # 业务逻辑层
│       │   ├── impl/               # 服务实现
│       │   └── I*Service.java       # 服务接口
│       ├── Mapper/                 # 数据访问层（MyBatis-Plus）
│       ├── Entity/                 # 实体类
│       ├── DTO/                    # 数据传输对象
│       ├── VO/                     # 视图对象
│       ├── Config/                 # 配置类
│       ├── Annotation/             # 自定义注解
│       ├── Aspect/                 # AOP 切面
│       ├── Interceptor/           # 拦截器
│       ├── Exception/              # 异常处理
│       ├── Response/               # 统一响应
│       └── Util/                   # 工具类
│
└── Log/                            # 前端项目
    ├── vue-project/                # 管理后台
    │   └── src/
    │       ├── views/              # 页面组件
    │       │   ├── admin/          # 管理员管理
    │       │   ├── user/           # 用户管理
    │       │   ├── organization/   # 组织架构
    │       │   └── system/         # 系统设置
    │       ├── api/                # API 接口
    │       ├── stores/             # Pinia 状态
    │       └── router/             # 路由配置
    │
    ├── enterprise-app/              # 企业端应用
    │   └── src/
    │       └── views/              # 员工、部门、考勤、薪资配置
    │
    └── employee-app/               # 员工端应用
        └── src/
            └── views/              # 考勤打卡、请假申请、工资查询
```

## 功能模块

### 1. 组织架构管理

- 组织管理（Organization）
- 部门管理（Department）
- 职位管理（Position）

### 2. 用户权限管理

- 用户管理（Users）
- 角色管理（Roles）
- 权限管理（Permissions）
- 用户角色分配
- 角色权限分配

### 3. 考勤管理

- 考勤规则配置（C_AttendanceRule）
- 员工考勤记录（E_AttendanceRecord）

### 4. 请假管理

- 请假申请（E_LeaveApplication）

### 5. 薪资管理

- 薪资模板配置（C_SalaryTemplate）
- 员工工资单（E_SalarySlip）

### 6. 系统管理

- 管理员管理（Admin）
- 操作日志（OperationLog）
- 安全日志（SecurityLog）
- 系统设置（SystemSettings）
- 数据备份（BackupRecords）

### 7. 文件管理

- 本地上传
- 阿里云 OSS 云存储

## 数据库

### 核心数据表

| 模块 | 表名 | 说明 |
|------|------|------|
| 组织 | organization, departments, positions | 组织架构 |
| 用户 | users, user_roles | 用户及角色关联 |
| 权限 | roles, permissions, role_permissions | RBAC 权限模型 |
| 考勤 | attendance_record, attendance_rule | 考勤记录与规则 |
| 请假 | leave_application | 请假申请 |
| 薪资 | salary_template, salary_slip | 薪资模板与工资单 |
| 日志 | operation_log, security_log, system_logs | 系统日志 |
| 系统 | admin, system_settings, backup_records | 系统配置 |

## 构建与运行

### 后端启动

```bash
cd demo
mvn spring-boot:run
```

### 前端启动

**管理后台**
```bash
cd Log/vue-project
yarn install
yarn run dev
```

**企业端**
```bash
cd Log/enterprise-app
yarn install
yarn run dev
```

**员工端**
```bash
cd Log/employee-app
yarn install
yarn run dev
```

### 前端构建

```bash
yarn run build
```

## 接口文档

启动后端服务后访问：http://127.0.0.1:8081/myAPI/doc.html

## 环境要求

- JDK 17+
- Node.js 20.19.0+
- MySQL 8.0+
- Redis 6.0+

---

## Git 使用指南

### 检查 Git 状态

```bash
git status
```

### 初始化 Git 仓库

```bash
git init
```

### 添加远程仓库

```bash
git remote add origin https://gitee.com/你的用户名/仓库名.git
```

### 修改远程仓库（如已存在）

```bash
git remote set-url origin https://gitee.com/wenwei1130/myapi.git
```

### 配置 Git 用户信息

```bash
git config --global user.name 'LIANG'
git config --global user.email 'm15260655179@163.com'
git config --list
```

### 提交代码

```bash
# 添加所有文件到暂存区
git add .

# 提交更改
git commit -m "提交信息"

# 推送到远程仓库
git push -u origin main
# 或如果是 master 分支
git push -u origin master
```

### 常用 Git 命令

```bash
git status              # 查看当前状态
git remote -v           # 查看远程仓库
git pull origin main    # 拉取远程更新
git log                 # 查看提交历史
```

### .gitignore 配置

```
# 依赖目录
node_modules/

# 构建输出
dist/
build/

# 环境变量
.env.local
.env.*.local

# 日志文件
npm-debug.log*
yarn-debug.log*
yarn-error.log*

# 编辑器文件
.vscode/
.idea/
```