# 更新日志

本文件记录项目的所有重要变更。

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

---

## [1.1.0] - 2026-01-02

### 新增
- **MCP 项目管理页面** (`/mcp/manage`)
  - 可视化管理 MCP 项目
  - 一键激活/切换项目
  - Cursor 配置一键复制
  - MCP 端点信息展示
  - 文档资源快速访问
  - 可用工具列表展示
- **MCP 项目管理工具**
  - `currentMcpProject` - 查看当前激活的 MCP 项目
  - `mcpProjectList` - 查看所有 MCP 项目列表
  - `activeMcpProject` - 激活指定的 MCP 项目
  - `initMcpProject` - 初始化新的 MCP 项目
- README 新增 MCP 工具使用指南章节
- ResourceService 使用指南更新，包含 MCP 项目管理流程

### 变更
- 优化 MagicAPIScript.md 脚本规范文档排版
- 统一文档中的数据库名为 `magic-api-new`
- 更新端口号为 9999（与实际配置一致）
- 更新默认密码为 123456（与实际配置一致）

### 移除
- 移除 WebSocket 相关功能和依赖
  - 删除 `spring-boot-starter-websocket` 依赖
  - 删除 `spring-security-messaging` 依赖
  - 删除配置文件中的 WebSocket 配置
  - 删除文档中的 WebSocket 相关说明

### 修复
- 清理 pom.xml 中重复的 Lombok 依赖
- 清理遗留的 JVM 日志文件（hs_err_pid*.log, replay_pid*.log）

---

## [1.0.0] - 2025-12-31

### 新增
- 基于 Spring Boot 2.7.15 构建
- 集成 Magic API 2.2.2 框架
- MCP (Model Context Protocol) 服务端实现
  - SSE 连接端点
  - JSON-RPC 消息处理
- MCP 工具集
  - `showTables` - 查看数据库表
  - `showTableStructure` - 查看表结构
  - `showTableData` - 查看表数据
  - `querySql` - 执行查询 SQL
  - `excuteSql` - 执行增删改 SQL
  - `showApis` - 查看 API 列表
  - `showApiByPath` - 查看 API 详情
  - `createApi` - 创建/更新 API
  - `testApi` - 测试 API
- MCP 资源
  - Magic-API 脚本编写规范文档
  - 系统信息
  - 应用配置
  - 使用指南
- Swagger 文档集成
- Druid 数据库连接池
- 统一响应格式（Wrapper）
- 全局异常处理

---

## 版本说明

- **主版本号**：不兼容的 API 变更
- **次版本号**：向下兼容的功能新增
- **修订号**：向下兼容的问题修复

