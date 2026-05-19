# 图书管理系统 - 前端

基于 Vue 3 + Element Plus 构建的企业级在线图书管理系统前端界面。

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vue Router 4** - 路由管理器
- **Pinia** - 状态管理
- **Element Plus** - Vue 3 组件库
- **Axios** - HTTP 客户端
- **ECharts** - 图表库
- **Vite** - 前端构建工具
- **Sass** - CSS 预处理器
- **Day.js** - 日期处理库

## 功能特性

### 通用功能
- 🔐 用户登录/注册
- 🎯 基于角色的权限控制（管理员/读者）
- 📊 数据统计仪表盘
- 📱 响应式布局设计

### 读者功能
- 📚 图书检索与详情查看
- 📖 图书借阅
- 🔄 图书续借
- ✅ 图书归还
- 📋 个人借阅记录查询

### 管理员功能
- ➕ 图书新增/编辑/删除
- 👥 用户管理
- 📋 全部借阅记录查看
- ⚠️ 逾期提醒
- 📊 借阅统计分析

## 项目结构

```
frontend/
├── src/
│   ├── api/              # API 接口封装
│   │   ├── auth.js
│   │   ├── book.js
│   │   ├── borrow.js
│   │   └── user.js
│   ├── components/       # 公共组件
│   │   └── Layout.vue
│   ├── router/           # 路由配置
│   │   └── index.js
│   ├── stores/           # Pinia 状态管理
│   │   └── user.js
│   ├── styles/           # 全局样式
│   │   └── index.scss
│   ├── utils/            # 工具函数
│   │   └── request.js
│   ├── views/            # 页面组件
│   │   ├── Login.vue
│   │   ├── Home.vue
│   │   ├── Books.vue
│   │   ├── Borrows.vue
│   │   └── Users.vue
│   ├── App.vue
│   └── main.js
├── index.html
├── vite.config.js
└── package.json
```

## 快速开始

### 环境要求

- Node.js >= 16.0.0
- npm >= 7.0.0

### 安装依赖

```bash
cd frontend
npm install
```

### 开发模式

```bash
npm run dev
```

访问 http://localhost:5173

### 生产构建

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

## 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| reader1 | 123456 | 读者 |
| reader2 | 123456 | 读者 |

## 页面说明

### 登录页
- 支持登录和注册切换
- 表单验证
- 友好的错误提示

### 首页
- 数据统计卡片（图书总数、注册用户、借阅中、累计借阅）
- 借阅趋势图表
- 图书分类占比图表
- 热门图书 TOP 5 榜单

### 图书管理
- 多条件搜索（书名、作者、ISBN、分类）
- 图书列表展示
- 图书详情查看
- 图书借阅（读者）
- 图书新增/编辑/删除（管理员）

### 借阅管理
- 我的借阅记录
- 全部借阅记录（管理员）
- 逾期提醒（管理员）
- 归还/续借操作

### 用户管理（管理员）
- 用户列表展示
- 新增管理员
- 用户启用/禁用

## 代理配置

Vite 开发服务器已配置代理，将 `/api` 路径的请求转发到后端：

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

## 后端接口

前端通过 RESTful API 与后端交互，详细接口文档请参考后端项目 README。

## License

MIT
