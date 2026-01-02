# Swagger 集成使用指南

## 概述

本项目已成功集成 Swagger 文档生成功能，支持自动生成 API 文档和在线接口测试。

## 访问地址

启动项目后，可以通过以下地址访问 Swagger 文档：

- **Swagger UI 界面**: http://localhost:9999/swagger-ui/index.html
- **API 文档 JSON**: http://localhost:9999/v2/api-docs

## 功能特性

### 1. 自动文档生成
- 自动扫描 Controller 中的接口
- 生成详细的 API 文档
- 支持接口描述、参数说明、返回值说明

### 2. 在线接口测试
- 直接在 Swagger UI 中测试接口
- 支持各种 HTTP 方法（GET、POST、PUT、DELETE）
- 实时查看请求和响应结果

### 3. Magic API 集成
- Magic API 创建的接口会自动出现在 Swagger 文档中
- 支持 Magic API 接口的在线测试
- 统一的文档展示

## 使用示例

### Controller 注解使用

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

    @PostMapping("/test")
    @ApiOperation(value = "测试接口", notes = "用于测试的示例接口")
    public Wrapper<Map<String, Object>> test(
            @ApiParam(value = "测试参数", required = true) @RequestParam String param,
            @ApiParam(value = "可选参数") @RequestParam(required = false) String optional) {
        // 接口实现
    }
}
```

### 常用 Swagger 注解

| 注解 | 说明 | 示例 |
|------|------|------|
| `@Api` | 标注在类上，描述 Controller 的作用 | `@Api(tags = "用户管理")` |
| `@ApiOperation` | 标注在方法上，描述接口的作用 | `@ApiOperation(value = "获取用户信息")` |
| `@ApiParam` | 标注在参数上，描述参数的作用 | `@ApiParam(value = "用户ID", required = true)` |
| `@ApiModel` | 标注在实体类上，描述模型的作用 | `@ApiModel(description = "用户信息")` |
| `@ApiModelProperty` | 标注在实体类属性上，描述属性的作用 | `@ApiModelProperty(value = "用户名")` |

## Magic API 与 Swagger 集成

### 1. 自动集成
Magic API 框架会自动将创建的接口集成到 Swagger 文档中：

- 在 Magic API 管理界面创建的接口会自动出现在 Swagger UI 中
- 支持接口描述、参数说明等信息的展示
- 可以在 Swagger UI 中直接测试 Magic API 接口

### 2. 配置说明
在 `application.yml` 中配置 Magic API 的 Swagger 相关设置：

```yaml
magic-api:
  swagger:
    enable: true                   # 开启Swagger文档生成
    base-package: com.example.magicapi # Swagger扫描包路径
    title: Magic API 演示项目      # API文档标题
    description: 基于Magic API框架的快速开发演示项目API文档 # API文档描述
    version: 1.0.0                # API版本
```

## 测试接口

### 1. 示例接口
项目提供了以下示例接口用于测试：

- `GET /demo/info` - 获取系统信息
- `GET /demo/health` - 健康检查
- `POST /demo/test` - 测试接口
- `GET /demo/magic-api-url` - 获取相关地址

### 2. 测试步骤
1. 访问 Swagger UI 界面
2. 找到对应的接口
3. 点击 "Try it out" 按钮
4. 填写参数（如果需要）
5. 点击 "Execute" 执行
6. 查看响应结果

## 自定义配置

### 1. 修改 Swagger 配置
编辑 `SwaggerConfig.java` 文件来自定义 Swagger 配置：

```java
@Configuration
@EnableSwagger2
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example.magicapi"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Magic API 演示项目")
                .description("基于Magic API框架的快速开发演示项目API文档")
                .version("1.0.0")
                .contact(new Contact("Magic API Demo", "", "demo@example.com"))
                .build();
    }
}
```

### 2. 添加认证
如果需要为 Swagger 添加认证，可以配置安全方案：

```java
@Bean
public Docket createRestApi() {
    return new Docket(DocumentationType.SWAGGER_2)
            .apiInfo(apiInfo())
            .securitySchemes(Arrays.asList(
                new ApiKey("Bearer Token", "Authorization", "header")
            ))
            .select()
            .apis(RequestHandlerSelectors.basePackage("com.example.magicapi"))
            .paths(PathSelectors.any())
            .build();
}
```

## 常见问题

### 1. Swagger UI 无法访问
**解决方案**：
- 检查项目是否正常启动
- 确认端口 9999 没有被占用
- 检查 `WebConfig.java` 中的静态资源配置

### 2. 接口文档不显示
**解决方案**：
- 确认 Controller 使用了正确的 Swagger 注解
- 检查 `@EnableSwagger2` 注解是否添加
- 确认扫描包路径配置正确

### 3. Magic API 接口不显示
**解决方案**：
- 确认 Magic API Swagger 插件已添加
- 检查 Magic API 配置中的 Swagger 设置
- 确认 Magic API 接口已正确创建

## 最佳实践

1. **接口描述**：为每个接口添加清晰的描述和说明
2. **参数验证**：使用 `@ApiParam` 注解描述参数的作用和约束
3. **响应示例**：提供清晰的响应示例和错误码说明
4. **版本管理**：合理使用 API 版本号管理接口变更
5. **安全考虑**：在生产环境中考虑添加认证和授权

## 更多资源

- [Swagger 官方文档](https://swagger.io/docs/)
- [SpringFox 文档](https://springfox.github.io/springfox/)
- [Magic API 官方文档](https://www.ssssssss.org/magic-api)