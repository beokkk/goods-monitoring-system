# 日用品库存与效期管理系统 - 前端

基于 Vue 3 + Vite + Element Plus + Pinia + Axios + ECharts 的日用品库存与效期管理系统前端项目。

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 下一代前端构建工具
- **Vue Router** - 官方路由管理器
- **Pinia** - Vue 官方状态管理库
- **Element Plus** - 基于 Vue 3 的组件库
- **Axios** - HTTP 客户端
- **ECharts** - 可视化图表库

## 项目结构

```
src/
├── api/                    # API 接口封装
│   ├── request.js          # Axios 实例配置（拦截器）
│   ├── auth.js             # 认证相关 API
│   ├── item.js             # 物品管理 API
│   ├── reminder.js         # 效期提醒 API
│   ├── stat.js             # 统计数据 API
│   └── admin.js            # 管理员功能 API
├── components/             # 公共组件
│   ├── Layout.vue          # 布局组件（侧边栏+头部+内容区）
│   └── Breadcrumb.vue      # 面包屑组件
├── router/                 # 路由配置
│   └── index.js            # 路由定义+路由守卫
├── stores/                 # Pinia 状态管理
│   ├── user.js             # 用户信息、token、角色
│   ├── notice.js           # 未读消息、通知列表
│   └── item.js             # 物品列表、分类、位置
├── utils/                  # 工具函数
│   ├── date.js             # 日期格式化、效期状态计算
│   ├── download.js         # 文件下载处理
│   └── validators.js       # 表单校验规则
├── views/                  # 页面视图
│   ├── Login.vue           # 登录页
│   ├── Register.vue        # 注册页
│   ├── Dashboard.vue       # 个人仪表盘
│   ├── Items.vue           # 物品管理列表
│   ├── ItemDetail.vue      # 物品详情页
│   ├── ItemForm.vue        # 物品添加/编辑页
│   ├── ReminderBoard.vue   # 效期提醒看板
│   ├── Statistics.vue      # 数据统计页
│   └── admin/              # 管理员页面
│       ├── UserManagement.vue    # 用户管理
│       ├── NoticeManagement.vue  # 公告管理
│       └── SystemLogs.vue        # 系统日志
├── App.vue                 # 根组件
└── main.js                 # 入口文件
```

## 快速开始

### 安装依赖

```bash
npm install
```

### 开发环境运行

```bash
npm run dev
```

### 生产环境构建

```bash
npm run build
```

### 预览生产构建

```bash
npm run preview
```

## 环境配置

### 开发环境代理

在 `vite.config.js` 中配置了代理，将 `/api` 请求转发到后端服务：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 生产环境

生产环境通过 `baseURL` 配置 API 地址，可在 `src/api/request.js` 中修改：

```javascript
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})
```

## 核心功能

### 1. 认证与授权

- JWT Token 自动附加到请求头
- 路由守卫实现登录验证
- 角色权限控制（普通用户/管理员）

### 2. 物品管理

- 物品 CRUD 操作
- 分类、位置筛选
- 卡片/列表视图切换
- 消耗、丢弃、标记用完操作

### 3. 效期提醒

- 看板展示过期/即将过期统计
- 即将过期（7天内）物品列表
- 已过期物品列表

### 4. 数据统计

- 分类统计饼图
- 位置统计柱状图
- Excel 数据导出

### 5. 管理员功能

- 用户管理（启用/禁用、重置密码、删除）
- 公告发布与管理
- 系统日志查看

## API 接口规范

所有 API 响应遵循统一格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

错误码说明：
- `200` - 成功
- `400` - 请求参数错误
- `401` - 未登录或 token 过期
- `403` - 无权限
- `404` - 资源不存在
- `500` - 服务器内部错误

## 浏览器支持

- Chrome >= 80
- Firefox >= 75
- Safari >= 13
- Edge >= 80

## 许可证

MIT
