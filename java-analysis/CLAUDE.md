# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

Java 分析服务项目 — 从 MySQL（`stock_data` 库）读取 Python 已入库的股票数据，执行指标计算、策略筛选、评分、回测等分析，结果写回 MySQL，同时为 Vue 前端提供 REST API。

## 技术栈

- Java 17, Spring Boot 3.3.5, MyBatis 3.x, MySQL 8.x, Maven
- PageHelper 分页插件，Lombok（但当前实体类未使用，手写了 getter/setter）

## 常用命令

```bash
# 编译
mvn compile

# 运行（dev profile，端口 8080）
mvn spring-boot:run

# 打包
mvn package -DskipTests

# 运行测试
mvn test

# 运行单个测试类
mvn test -Dtest=ClassName
```

## 架构

分层架构：`controller → service → mapper（MyBatis 注解）`

- **controller** — `@RestController`，统一返回 `Map.of("code", 0, "data", ..., "total", ..., "pageNum", ..., "pageSize", ..., "pages", ...)`
- **service** — 薄层，直接委托给 mapper，无业务逻辑
- **mapper** — MyBatis 注解方式（`@Select` / `@Param`），无 XML mapper 文件。`MyBatisConfig` 通过 `@MapperScan("com.lv.stockservice.mapper")` 扫描
- **entity** — 纯 POJO，属性名 camelCase，DB 字段 snake_case，MyBatis 配置了 `map-underscore-to-camel-case: true` 自动映射

## 关键约定

- 统一 API 格式：`Map.of("code", 0, "data", <payload>)`，分页接口附加 `total/pageNum/pageSize/pages`
- 数据库连接敏感信息通过环境变量 `${DB_USERNAME}` / `${DB_PASSWORD}` 注入，默认值 `root/123456` 仅用于本地开发
- MyBatis 打日志级别：`com.lv.stockservice: DEBUG`
- 包结构固定：`com.lv.stockservice` 为根包
- **创建 CRUD 前**，必须先读取 `~/lv_repo/lv_stock_win/mysql_table_file` 目录下对应的表结构文件，以准确的字段名和类型为准
- **controller 接口编写后**，必须在 `/Users/lv/lv_repo/lv_stock_win/java-api-docs/` 目录下输出对应的接口文档，供 Vue 前端项目接入
