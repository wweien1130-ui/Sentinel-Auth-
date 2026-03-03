MYAPI


接口文档:
http://localhost:8081/myAPI/swagger-ui.html


## 项目介绍

## 项目技术栈

- 后端：Spring Boot
- 数据库：MySQL
- 前端：Vue.js

### 项目结构

### 构建
```shell
yarn run build
```


## git文件上传





检查Git是否已初始化


#### 在项目根目录下执行
```shell
git status
```

#### 初始化Git仓库
```shell
git init
```

#### 添加远程仓库地址（需要先在Gitee创建仓库）
```shell
git remote add origin https://gitee.com/你的用户名/仓库名.git
```
#### 如果提示远程仓库已存在，执行以下命令：
```shell
git remote set-url origin https://gitee.com/wenwei1130/myapi.git
```

#### 本地Git配置
确保你提交的代码身份被 Gitee 正确识别
```shell
git config --global user.name 'LIANG' 
git config --global user.email 'm15260655179@163.com'
# 检查配置
git config --list

```

#### 上传文件到Gitee
```shell
# 1. 添加所有文件到暂存区
git add .

# 2. 提交更改
git commit -m "初始提交：Vue 3管理系统前端项目"

# 3. 推送到Gitee（首次推送需要设置上游分支）
git push -u origin main

# 如果默认分支是master，使用：
git push -u origin master
```

#### 常用Git命令
```shell
# 查看当前状态
git status

# 查看远程仓库
git remote -v

# 拉取远程更新
git pull origin main

# 查看提交历史
git log
```

#### 注意事项
忽略不需要上传的文件
确保您的项目中有 .gitignore 文件，内容应该包含：
```shell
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