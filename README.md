# EasyFarm 易农购

<p align="center">
  <b>一个现代化的农产品电商平台，连接农户与消费者</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.5-brightgreen" alt="Vue">
  <img src="https://img.shields.io/badge/TypeScript-5.6-blue" alt="TypeScript">
  <img src="https://img.shields.io/badge/MySQL-9.5-blue" alt="MySQL">
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="License">
</p>

---

## 项目简介

EasyFarm（易农购）是一个全栈农产品电商平台，旨在为农户提供便捷的线上销售渠道，为消费者提供优质、可追溯的农产品购买体验。平台支持农户入驻、商品发布、订单管理等完整的电商业务流程。

## 核心功能

### 用户管理
- 用户注册与登录
- 多角色权限控制（管理员、农户、消费者）
- JWT Token 认证
- 个人信息管理

### 农户管理
- 农户实名认证申请
- 认证资料审核
- 农户状态管理

### 店铺管理
- 店铺创建与信息维护
- 店铺营业状态管理
- 店铺数据统计

### 商品管理
- 商品分类管理（树形结构）
- 商品信息发布与编辑
- 商品上下架管理
- 商品审核流程
- 商品数据统计（销量、浏览量）

### 订单管理
- 购物车功能
- 订单创建与支付
- 订单状态流转（待支付 → 已支付 → 已发货 → 已完成）
- 订单详情查看

### 系统管理
- 角色权限管理
- 菜单权限配置
- 内容运营管理

## 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.5.7 | 核心框架 |
| Spring Security | - | 安全框架 |
| MyBatis-Plus | 3.5.11 | ORM框架 |
| MySQL | 9.5 | 数据库 |
| Redis | - | 缓存 |
| JWT | 0.12.6 | Token认证 |
| Knife4j | 4.4.0 | API文档 |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5 | 渐进式JavaScript框架 |
| TypeScript | 5.6 | 类型安全 |
| Vite | 7.1 | 构建工具 |
| Element Plus | 2.11 | UI组件库 |
| Pinia | 3.0 | 状态管理 |
| Vue Router | 4.5 | 路由管理 |
| Tailwind CSS | 4.1 | 原子化CSS |
| ECharts | 6.0 | 图表库 |
| Axios | 1.12 | HTTP客户端 |

## 项目结构

```
easyfarm/
├── easyfarm-backend/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/easyfarm/
│   │   │   │   ├── annotation/    # 自定义注解
│   │   │   │   ├── common/        # 公共模块
│   │   │   │   ├── config/        # 配置类
│   │   │   │   ├── controller/    # 控制器
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── mapper/        # 数据访问层
│   │   │   │   ├── service/       # 业务逻辑层
│   │   │   │   └── utils/         # 工具类
│   │   │   └── resources/
│   │   │       ├── mapper/        # MyBatis XML
│   │   │       ├── application.yml
│   │   │       └── easyfarm.sql   # 数据库脚本
│   │   └── test/
│   └── pom.xml
│
└── easyfarm-web/              # 前端项目
    ├── src/
    │   ├── api/               # API接口
    │   ├── assets/            # 静态资源
    │   ├── components/        # 组件
    │   ├── config/            # 配置
    │   ├── directives/        # 自定义指令
    │   ├── hooks/             # 组合式函数
    │   ├── locales/           # 国际化
    │   ├── router/            # 路由配置
    │   ├── store/             # 状态管理
    │   ├── types/             # 类型定义
    │   ├── utils/             # 工具函数
    │   └── views/             # 页面视图
    ├── package.json
    └── vite.config.ts
```

## 数据库设计

### 核心数据表

| 表名 | 说明 |
|------|------|
| user | 用户基础表 |
| role | 角色表 |
| user_role | 用户角色关联表 |
| admin | 管理员表 |
| farmer | 农户资料表 |
| consumer | 消费者资料表 |
| shop | 店铺信息表 |
| product | 商品信息表 |
| product_category | 商品分类表 |
| order | 订单表 |
| order_detail | 订单明细表 |
| shopping_cart | 购物车表 |
| address | 收货地址表 |

## 快速开始

### 环境要求

- JDK 17+
- Node.js 20.19+
- pnpm 8.8+
- MySQL 8.0+
- Redis 6.0+

### 后端启动

```bash
# 进入后端目录
cd easyfarm-backend

# 创建数据库并导入SQL
mysql -u root -p -e "CREATE DATABASE easyfarm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p easyfarm < src/main/resources/easyfarm.sql

# 修改数据库配置
# 编辑 src/main/resources/application.yml，修改数据库连接信息

# 启动项目
mvn spring-boot:run
```

后端服务启动后访问：
- API接口：http://localhost:8080
- API文档：http://localhost:8080/doc.html

### 前端启动

```bash
# 进入前端目录
cd easyfarm-web

# 安装依赖
pnpm install

# 启动开发服务器
pnpm dev
```

前端服务启动后访问：http://localhost:5173

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |

## 项目截图

### 登录页面
![登录页面](screenshots/login.png)

### 控制台首页
![控制台首页](screenshots/dashboard.png)

### 农户认证
![农户认证](screenshots/farmer-auth.png)

### 商品管理
![商品管理](screenshots/product-list.png)

### 订单管理
![订单管理](screenshots/order-list.png)

## 开发计划

- [ ] 支付系统集成
- [ ] 物流跟踪
- [ ] 消息通知
- [ ] 数据报表
- [ ] 移动端适配

## 贡献指南

欢迎提交 Issue 和 Pull Request 参与项目开发。

## 许可证

[MIT License](LICENSE)

---

<p align="center">
  Made with ❤️ by EasyFarm Team
</p>
