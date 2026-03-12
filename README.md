# EasyFarm Backend

<p align="center">
  <b>易农场 - 后端服务</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-17-orange" alt="Java">
  <img src="https://img.shields.io/badge/MySQL-9.5-blue" alt="MySQL">
  <img src="https://img.shields.io/badge/Redis-7.0-red" alt="Redis">
  <img src="https://img.shields.io/badge/MyBatis%20Plus-3.5.11-green" alt="MyBatis Plus">
</p>

## 项目简介

EasyFarm 后端服务，基于 Spring Boot 3 构建的跨平台助农电商系统 API，提供用户认证、商品管理、订单处理等核心业务接口。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.5.7 | 核心框架 |
| Spring Security | - | 安全框架，权限认证 |
| MyBatis-Plus | 3.5.11 | ORM框架，简化数据库操作 |
| MySQL | 9.5 | 关系型数据库 |
| Redis | - | 缓存、Token存储 |
| JWT | 0.12.6 | 无状态Token认证 |
| Knife4j | 4.4.0 | API文档（Swagger增强） |
| Lombok | - | 简化实体类代码 |

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 6.0+

### 启动项目

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE easyfarm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 导入SQL
mysql -u root -p easyfarm < src/main/resources/easyfarm.sql

# 修改配置
# 编辑 src/main/resources/application.yml

# 启动
mvn spring-boot:run
```

### API文档

启动后访问：http://localhost:8080/doc.html

## 相关仓库

| 仓库 | 说明 |
|------|------|
| [easyfarm](https://gitee.com/easyfarm/easyfarm) | 项目文档 |
| [easyfarm-web](https://gitee.com/easyfarm/easyfarm-web) | 前端项目 |

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |

---

<p align="center">
  Made with ❤️ by EasyFarm Team
</p>
