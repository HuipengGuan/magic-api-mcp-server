# Magic API 演示项目

这是一个基于 Magic API 框架的快速开发演示项目，展示了如何使用 Magic API 进行接口的快速开发和部署。

## 项目特性

- 🚀 基于 Spring Boot 2.7.15
- 🎯 集成 Magic API 2.2.2 框架
- 📊 支持 MySQL 数据库
- 🔧 使用 Druid 连接池
- 📝 统一响应格式
- 🛡️ 全局异常处理
- 📋 集成 Swagger 文档生成
- 🔌 支持 Magic API Swagger 插件

## 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+

## 快速开始

### 1. 数据库准备

执行 `src/main/resources/sql/init.sql` 脚本创建数据库和表：

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS `magic-api-new` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE `magic-api-new`;

-- 执行脚本中的建表语句...
```

### 2. 配置修改

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/magic-api-new?autoReconnect=true&useUnicode=true&characterEncoding=utf-8&autoReconnect=true&serverTimezone=Asia/Shanghai
    username: root  # 修改为你的数据库用户名
    password: 123456  # 修改为你的数据库密码
```

### 3. 启动项目

```bash
# 编译项目
mvn clean compile

# 启动项目
mvn spring-boot:run
```

### 4. 访问管理界面

项目启动成功后，访问以下地址：

- **MCP 项目管理页面**: http://localhost:9999/mcp/manage
- **Magic API 管理界面**: http://localhost:9999/api/web/index.html
- **Swagger 文档界面**: http://localhost:9999/swagger-ui/index.html
- **API 文档 JSON**: http://localhost:9999/v2/api-docs

- **默认用户名**: admin
- **默认密码**: 123456

## Swagger 文档使用

### 访问 Swagger UI

项目集成了 Swagger 文档生成功能，启动项目后可以访问：

- **Swagger UI 界面**: http://localhost:9999/swagger-ui/index.html
- **API 文档 JSON**: http://localhost:9999/v2/api-docs

### Swagger 注解使用

在 Controller 中使用 Swagger 注解来生成文档：

```java
@RestController
@RequestMapping("/demo")
@Api(tags = "演示接口", description = "Magic API演示项目示例接口")
public class DemoController {

    @GetMapping("/info")
    @ApiOperation(value = "获取系统信息", notes = "返回系统基本信息和Magic API状态")
    public Wrapper<Map<String, Object>> getSystemInfo() {
        // 接口实现
    }
}
```

### Magic API 与 Swagger 集成

Magic API 框架支持自动生成 Swagger 文档：

1. 在 Magic API 管理界面创建接口时，会自动生成对应的 Swagger 文档
2. 支持接口描述、参数说明、返回值说明等
3. 可以在 Swagger UI 中直接测试 Magic API 创建的接口

## Magic API 使用指南

### 创建第一个接口

1. 登录 Magic API 管理界面
2. 点击"新建接口"
3. 选择接口类型（GET/POST/PUT/DELETE）
4. 填写接口路径和描述
5. 编写接口逻辑（支持 SQL 查询、脚本逻辑等）
6. 保存并发布接口

### 示例接口

#### 查询用户列表

```sql
-- 接口路径: /user/list
-- 请求方式: GET
-- 参数: page, size

SELECT * FROM sys_user 
WHERE 1=1
<if test="username != null and username != ''">
  AND username LIKE CONCAT('%', #{username}, '%')
</if>
ORDER BY create_time DESC
```

#### 添加用户

```sql
-- 接口路径: /user/add
-- 请求方式: POST
-- 参数: username, password, email, phone

INSERT INTO sys_user (username, password, email, phone, status) 
VALUES (#{username}, #{password}, #{email}, #{phone}, 1)
```

### 接口测试

在 Magic API 管理界面中，可以直接测试接口：

1. 选择要测试的接口
2. 点击"测试"按钮
3. 输入测试参数
4. 查看返回结果

## MCP 工具使用指南

本项目集成了 MCP（Model Context Protocol）协议，提供了一系列工具用于 AI 辅助开发。

### MCP 项目管理

使用 MCP 工具前，需要先确认或初始化 MCP 项目。推荐的使用流程如下：

#### 步骤 1：查看当前 MCP 项目

首次使用时，先调用 `currentMcpProject` 工具查看当前激活的项目状态：

```
GET /mcpServers/currentMcpProject
参数：无
```

**成功返回（已有激活项目）：**

```json
{
    "code": 200,
    "message": "success",
    "data": {
        "projectId": 1,
        "projectName": "测试项目",
        "projectRootPath": "/test/v1",
        "isActive": true,
        "projectDescribe": "测试测试测试"
    }
}
```

**失败返回（未激活项目）：**

```json
{
    "code": -1,
    "message": "当前未激活mcp项目，请查看所有mcp项目选择性激活或创建mcp项目",
    "data": null
}
```

#### 步骤 2：查看 MCP 项目列表

如果当前未激活项目，可以查看所有已创建的项目列表：

```
GET /mcpServers/mcpProjectList
参数：无
```

**成功返回（有项目）：**

```json
{
    "code": 200,
    "message": "success",
    "data": [
        {
            "projectId": 1,
            "projectName": "测试项目",
            "projectRootPath": "/test/v1",
            "isActive": true,
            "projectDescribe": "测试测试测试"
        }
    ]
}
```

**失败返回（无项目）：**

```json
{
    "code": -1,
    "message": "未创建MCP项目，请初始化你的MCP项目",
    "data": null
}
```

#### 步骤 3A：激活已有项目

如果项目列表中有匹配的项目，可以激活指定项目继续工作：

```
GET /mcpServers/activeMcpProject
参数：projectId（从项目列表获取）
```

**成功返回：**

```json
{
    "code": 200,
    "message": "success",
    "data": "项目切换激活成功：{projectId=1, projectName=测试项目, projectRootPath=/test/v1, isActive=true, projectDescribe=测试测试测试}"
}
```

#### 步骤 3B：初始化新项目

如果项目列表中没有匹配的项目，可以创建新项目：

```
GET /mcpServers/initMcpProject
参数：
  - projectName: 项目名称（纯中文，如：学生管理系统）
  - projectRootPath: 项目根路径/接口前缀（如：/studentManageSystem）
  - projectDescribe: 项目描述（少于255字符）
```

**成功返回：**

```json
{
    "code": 200,
    "message": "success",
    "data": "项目初始化并激活成功"
}
```

### MCP 工具列表

| 工具名称 | 说明 |
|---------|------|
| `currentMcpProject` | 查看当前激活的 MCP 项目 |
| `mcpProjectList` | 查看所有 MCP 项目列表 |
| `activeMcpProject` | 激活指定的 MCP 项目 |
| `initMcpProject` | 初始化新的 MCP 项目 |
| `showTables` | 查看当前数据库所有表 |
| `showTableStructure` | 查看指定表的结构 |
| `showTableData` | 查看指定表的数据 |
| `querySql` | 执行查询 SQL 语句 |
| `excuteSql` | 执行增删改 SQL 语句 |
| `showApis` | 查看所有 API 接口列表 |
| `showApiByPath` | 按路径查询 API 接口详情 |
| `createApi` | 创建或更新 API 接口 |
| `testApi` | 测试 API 接口 |

## 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/example/magicapi/
│   │       ├── MagicApiDemoApplication.java  # 启动类
│   │       ├── base/                         # 基础类
│   │       │   ├── Wrapper.java              # 响应包装类
│   │       │   └── WrapMapper.java           # 响应工具类
│   │       ├── config/                       # 配置类
│   │       │   ├── SwaggerConfig.java        # Swagger 配置
│   │       │   └── WebConfig.java            # Web 配置
│   │       ├── controller/                   # 控制器
│   │       │   ├── DemoController.java       # 示例控制器
│   │       │   └── McpController.java        # MCP 协议控制器
│   │       ├── mcp/                          # MCP 协议相关
│   │       │   ├── model/                    # MCP 数据模型
│   │       │   └── service/                  # MCP 服务
│   │       ├── magicImpl/                    # Magic API 自定义实现
│   │       │   └── MyResultProvider.java     # 自定义结果处理器
│   │       └── exception/                    # 异常处理
│   │           └── GlobalExceptionHandler.java
│   └── resources/
│       ├── application.yml                   # 配置文件
│       ├── application-dev.yml               # 开发环境配置
│       ├── application-pro.yml               # 生产环境配置
│       ├── sql/
│       │   └── init.sql                      # 数据库初始化脚本
│       └── doc/                              # 文档目录
│           └── MagicAPIScript.md             # Magic API 脚本说明
└── pom.xml                                   # Maven 配置
```

## 常用配置说明

### Magic API 配置

```yaml
magic-api:
  web: /api/web                    # 管理界面路径
  show-sql: true                   # 显示 SQL
  sql-column-case: camel           # 列名转换
  security:
    username: admin                # 管理界面用户名
    password: 123456               # 管理界面密码
  resource:
    type: database                 # 接口存储方式
    table-name: magic_api_file     # 存储表名
  cache:
    enable: true                   # 开启缓存
    ttl: 3600000                  # 缓存时间（毫秒）
  swagger:
    enable: true                   # 开启Swagger文档生成
    base-package: com.example.magicapi # Swagger扫描包路径
    title: Magic API 演示项目      # API文档标题
    description: 基于Magic API框架的快速开发演示项目API文档 # API文档描述
    version: 1.0.0                # API版本
```

### Swagger 配置

项目使用 SpringFox 3.0.0 版本，支持：

- 自动生成 API 文档
- 在线接口测试
- 接口参数验证
- 响应示例展示
- Magic API 接口自动集成

## 注意事项

1. **数据库连接**: 确保 MySQL 服务正常运行，数据库连接信息正确
2. **端口占用**: 默认使用 9999 端口，如有冲突请修改配置
3. **权限管理**: Magic API 管理界面默认用户名密码为 admin/123456
4. **接口存储**: 接口配置存储在数据库的 `magic_api_file` 表中
5. **备份功能**: 建议定期备份 `magic_api_file` 和 `magic_backup_record` 表

## 更多信息

- [Magic API 官方文档](https://www.ssssssss.org/magic-api)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [Druid 连接池文档](https://github.com/alibaba/druid)

## 许可证

本项目基于 Apache 2.0 许可证开源。