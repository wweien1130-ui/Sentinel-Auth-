# vue-project

这是一个基于 Vue 3 + TypeScript + Vite 构建的管理系统前端项目。

## 项目概述

本项目是一个现代化的前端管理系统，采用 Vue 3 组合式 API 开发，集成了 Element Plus UI 组件库、Vue Router 路由管理、Pinia 状态管理等技术栈。

## 项目启动流程

### 1. 环境准备
- Node.js 版本要求：^20.19.0 || >=22.12.0
- 包管理器：npm 或 yarn

### 2. 安装依赖
```sh
npm install
```

### 3. 开发环境启动
```sh
npm run dev
```
启动后访问：http://localhost:5173/

### 4. 构建生产版本
```sh
npm run build
```

### 5. 预览生产构建
```sh
npm run preview
```

## 项目文件结构说明

```
vue-project/
├── src/                          # 源代码目录
│   ├── api/                      # API 接口封装
│   │   └── admin-api.ts          # 管理员相关 API
│   ├── components/               # 可复用组件
│   │   ├── Header.vue            # 头部导航组件
│   │   └── LeftMenu.vue          # 左侧菜单组件
│   ├── router/                   # 路由配置
│   │   └── index.ts              # 路由定义和配置
│   ├── stores/                   # 状态管理
│   │   └── counter.ts            # Pinia 状态示例
│   ├── styles/                   # 样式文件
│   │   ├── style.less            # 全局样式
│   │   └── var.less              # 样式变量
│   ├── utils/                    # 工具函数
│   │   ├── constants.ts          # 常量配置
│   │   ├── request.ts            # HTTP 请求封装
│   │   └── utils.ts              # 通用工具函数
│   ├── views/                    # 页面组件
│   │   ├── admin/                # 管理员相关页面
│   │   │   ├── AddorUpdate.vue   # 添加/编辑管理员
│   │   │   └── List.vue          # 管理员列表
│   │   ├── Welcome.vue           # 欢迎页面
│   │   └── index.vue             # 主页面（包含布局）
│   ├── App.vue                   # 根组件
│   └── main.ts                   # 应用入口文件
├── public/                       # 静态资源目录
├── package.json                  # 项目配置和依赖
└── index.html                    # HTML 模板文件
```

## 核心文件说明

### 路由流程 (router/index.ts)
- 根路径 `/` 自动重定向到 `/index`
- `/index` 为主页面，包含嵌套路由
- 嵌套路由包括：`/welcome`（欢迎页）、`/admin`（管理员列表）

### API 接口 (api/admin-api.ts)
- 封装管理员相关的 CRUD 操作
- 包含添加、修改、删除、查询列表等接口
- 基于 axios 进行 HTTP 请求封装

### 工具函数 (utils/)
- `constants.ts`: 项目常量配置（API URL、分页大小等）
- `request.ts`: HTTP 请求拦截器和响应处理
- `utils.ts`: 本地存储操作等通用工具

### 样式系统 (styles/)
- 使用 Less 预处理器
- 支持 CSS 变量和主题定制
- 全局样式和组件样式分离

## 技术栈

- **框架**: Vue 3 + TypeScript
- **构建工具**: Vite
- **UI 组件库**: Element Plus
- **路由**: Vue Router 5
- **状态管理**: Pinia
- **HTTP 客户端**: Axios
- **样式**: Less
- **代码规范**: ESLint + Prettier

This template should help get you started developing with Vue 3 in Vite.

## Recommended IDE Setup

[VS Code](https://code.visualstudio.com/) + [Vue (Official)](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur).

## Recommended Browser Setup

- Chromium-based browsers (Chrome, Edge, Brave, etc.):
  - [Vue.js devtools](https://chromewebstore.google.com/detail/vuejs-devtools/nhdogjmejiglipccpnnnanhbledajbpd)
  - [Turn on Custom Object Formatter in Chrome DevTools](http://bit.ly/object-formatters)
- Firefox:
  - [Vue.js devtools](https://addons.mozilla.org/en-US/firefox/addon/vue-js-devtools/)
  - [Turn on Custom Object Formatter in Firefox DevTools](https://fxdx.dev/firefox-devtools-custom-object-formatters/)

## Type Support for `.vue` Imports in TS

TypeScript cannot handle type information for `.vue` imports by default, so we replace the `tsc` CLI with `vue-tsc` for type checking. In editors, we need [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) to make the TypeScript language service aware of `.vue` types.

## Customize configuration

See [Vite Configuration Reference](https://vite.dev/config/).

## Project Setup

```sh
npm install
```

### Compile and Hot-Reload for Development

```sh
npm run dev
```

### Type-Check, Compile and Minify for Production

```sh
npm run build
```

### Lint with [ESLint](https://eslint.org/)

```sh
npm run lint
```