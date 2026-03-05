# 安全设置功能实现说明

## 一、功能概述

管理员信息安全设置功能包含以下核心功能：

1. **密码修改** - 修改当前登录管理员的密码
2. **安全设置** - 管理邮箱验证、登录提醒、会话超时等
3. **登录设备管理** - 查看和管理已登录的设备
4. **安全日志** - 查看安全相关的操作记录

## 二、数据库初始化

执行以下 SQL 文件创建必要的表结构：

```bash
# 在 MySQL 中执行
mysql -u root -p your_database < src/main/resources/sql/security_log.sql
```

### 创建的表：

1. **security_log** - 安全日志表
   - 记录所有安全相关的操作
   - 包含操作类型、时间、IP、设备等信息

2. **admin_security_settings** - 管理员安全设置表
   - 存储每个管理员的安全设置
   - 包含邮箱验证、登录提醒、会话超时等配置

## 三、后端实现

### 1. 实体类

- `SecurityLog.java` - 安全日志实体
- `SecuritySettingsDTO.java` - 安全设置数据传输对象
- `ChangePasswordDTO.java` - 密码修改数据传输对象
- `LoginDeviceVO.java` - 登录设备视图对象
- `SecurityInfoVO.java` - 安全设置信息响应对象

### 2. Controller 接口

路径：`/admin/security-log`

| 接口 | 方法 | 说明 |
|------|------|------|
| `/changePassword` | POST | 修改密码 |
| `/securityInfo` | GET | 获取安全设置信息 |
| `/updateSecuritySettings` | POST | 更新安全设置 |
| `/loginLogs` | GET | 获取登录记录（分页） |
| `/forceLogout` | POST | 强制下线设备 |

### 3. Service 层

- `ISecurityLogService` - 安全日志服务接口
- `SecurityLogServiceImpl` - 安全日志服务实现

### 4. 主要功能实现

#### 修改密码
```java
@PostMapping("/changePassword")
public R<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto)
```

功能：
- 验证旧密码
- 验证新密码一致性
- 使用 BCrypt 加密新密码
- 记录安全日志

#### 获取安全设置信息
```java
@GetMapping("/securityInfo")
public R<SecurityInfoVO> getSecurityInfo()
```

返回：
- 安全设置配置
- 登录设备列表

#### 获取登录记录
```java
@GetMapping("/loginLogs")
public R<Map<String, Object>> getLoginLogs(@RequestParam Integer pageNum, @RequestParam Integer pageSize)
```

返回分页数据：
- records: 记录列表
- total: 总数
- current: 当前页
- size: 每页大小

## 四、前端实现

### 1. API 接口

文件：`src/api/security-api.ts`

```typescript
export const securityApi = {
    changePassword: (param) => post('/admin/security-log/changePassword', param),
    getSecurityInfo: () => get('/admin/security-log/securityInfo', {}),
    updateSecuritySettings: (params) => post('/admin/security-log/updateSecuritySettings', params),
    getLoginLogs: (pageNum, pageSize) => get('/admin/security-log/loginLogs', { pageNum, pageSize }),
    forceLogout: (token) => post('/admin/security-log/forceLogout', { token })
}
```

### 2. 页面组件

文件：`src/views/admin/Security.vue`

包含四个主要模块：
1. 密码修改表单
2. 安全设置开关
3. 登录设备管理表格
4. 安全日志表格（带分页）

### 3. 路由配置

```typescript
{
  path: '/admin/security',
  name: 'AdminSecurity',
  component: () => import('../views/admin/Security.vue')
}
```

## 五、使用流程

### 1. 访问安全设置页面

1. 登录系统
2. 点击左侧菜单 "管理员信息" -> "安全设置"

### 2. 修改密码

1. 输入当前密码
2. 输入新密码（至少 6 位）
3. 确认新密码
4. 点击"修改密码"按钮

### 3. 管理安全设置

- 开启/关闭邮箱验证
- 开启/关闭登录提醒
- 设置会话超时时间

### 4. 查看登录设备

- 查看所有登录设备的详细信息
- 可以强制下线其他设备

### 5. 查看安全日志

- 查看所有安全操作记录
- 支持分页浏览

## 六、注意事项

1. **密码加密** - 使用 BCrypt 加密算法
2. **会话管理** - 使用 Sa-Token 进行会话管理
3. **事务处理** - 关键操作使用事务保证数据一致性
4. **安全日志** - 所有安全操作都会记录日志
5. **权限控制** - 需要登录后才能访问

## 七、测试建议

1. 测试密码修改功能
2. 测试安全设置的保存
3. 测试登录设备列表显示
4. 测试强制下线功能
5. 测试安全日志记录

## 八、扩展建议

1. **邮箱验证** - 集成邮件服务实现真正的邮箱验证
2. **手机短信** - 添加手机短信验证功能
3. **两步验证** - 实现 TOTP 两步验证
4. **IP 限制** - 添加 IP 白名单功能
5. **设备指纹** - 实现设备指纹识别

## 九、常见问题

### Q: 为什么需要 VO？

A: VO（View Object）用于前后端数据交互，主要作用：
- 数据过滤：避免返回敏感字段
- 数据格式化：转换为前端友好的格式
- 解耦：实体类变化不影响前端
- 安全性：控制返回给前端的数据

### Q: 如何集成到现有项目？

A: 
1. 执行 SQL 建表语句
2. 确保已引入必要依赖（Sa-Token、MyBatis-Plus 等）
3. 复制相关代码文件
4. 配置路由和菜单
5. 测试功能

### Q: 安全设置存储在哪里？

A: 
- 当前实现使用默认设置（内存中）
- 建议创建 `admin_security_settings` 表持久化存储
- 可以参考提供的 SQL 脚本创建表结构