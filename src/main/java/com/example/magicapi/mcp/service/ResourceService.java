package com.example.magicapi.mcp.service;

import com.example.magicapi.mcp.model.Content;
import com.example.magicapi.mcp.model.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 资源服务实现
 * 提供资源列表和读取功能
 */
@Slf4j
@Service
public class ResourceService {

    private final Map<String, Resource> resources = new HashMap<>();

    public ResourceService() {
        initializeResources();
    }

    /**
     * 初始化资源列表
     */
    private void initializeResources() {
        // 资源 1: Magic-API 脚本编写规范
        Resource magicApiScript = new Resource();
        magicApiScript.setUri("resource://doc/magic-api-script");
        magicApiScript.setName("Magic-API 脚本编写规范");
        magicApiScript.setDescription("Magic-API 脚本语言编写指南，包含变量定义、数据库操作、参数验证、文件上传等完整规范");
        magicApiScript.setMimeType("text/markdown");
        resources.put("resource://doc/magic-api-script", magicApiScript);

        // 资源 2: 系统信息
        Resource systemInfo = new Resource();
        systemInfo.setUri("resource://system/info");
        systemInfo.setName("系统信息");
        systemInfo.setDescription("获取系统相关信息");
        systemInfo.setMimeType("text/plain");
        resources.put("resource://system/info", systemInfo);

        // 资源 3: 配置信息
        Resource appConfig = new Resource();
        appConfig.setUri("resource://config/app");
        appConfig.setName("应用配置");
        appConfig.setDescription("应用配置信息");
        appConfig.setMimeType("application/json");
        resources.put("resource://config/app", appConfig);

        // 资源 4: 帮助文档
        Resource helpGuide = new Resource();
        helpGuide.setUri("resource://help/guide");
        helpGuide.setName("使用指南");
        helpGuide.setDescription("MCP 服务器使用指南");
        helpGuide.setMimeType("text/markdown");
        resources.put("resource://help/guide", helpGuide);
    }

    /**
     * 列出所有可用资源
     */
    public List<Resource> listResources() {
        return new ArrayList<>(resources.values());
    }

    /**
     * 读取资源内容
     */
    public List<Content> readResource(String uri) {
        log.info("读取资源: {}", uri);

        Resource resource = resources.get(uri);
        if (resource == null) {
            Content errorContent = new Content();
            errorContent.setUri(uri);
            errorContent.setMimeType("text/plain");
            errorContent.setText("错误: 资源 '" + uri + "' 不存在");
            return Arrays.asList(errorContent);
        }

        String content = getResourceContent(uri);

        Content successContent = new Content();
        successContent.setUri(uri);
        successContent.setMimeType(resource.getMimeType());
        successContent.setText(content);
        return Arrays.asList(successContent);
    }

    /**
     * 获取资源内容
     */
    private String getResourceContent(String uri) {
        switch (uri) {
            case "resource://doc/magic-api-script":
                return getMagicApiScriptGuide();
            case "resource://system/info":
                return getSystemInfo();
            case "resource://config/app":
                return getAppConfig();
            case "resource://help/guide":
                return getHelpGuide();
            default:
                return "资源内容未实现";
        }
    }

    /**
     * 获取 Magic-API 脚本编写规范
     * 从 classpath 读取 doc/MagicAPIScript.md 文件
     */
    private String getMagicApiScriptGuide() {
        try {
            ClassPathResource resource = new ClassPathResource("doc/MagicAPIScript.md");
            InputStreamReader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
            String content = FileCopyUtils.copyToString(reader);
            log.info("成功读取 Magic-API 脚本规范文档，长度: {} 字符", content.length());
            return content;
        } catch (IOException e) {
            log.error("读取 Magic-API 脚本规范文档失败", e);
            return "错误: 无法读取 Magic-API 脚本规范文档 - " + e.getMessage();
        }
    }

    /**
     * 获取系统信息
     */
    private String getSystemInfo() {
        return String.format(
                "系统信息\n" +
                "==========\n" +
                "操作系统: %s\n" +
                "Java 版本: %s\n" +
                "可用内存: %d MB\n" +
                "处理器核心数: %d\n" +
                "系统时间: %s\n",
                System.getProperty("os.name"),
                System.getProperty("java.version"),
                Runtime.getRuntime().maxMemory() / 1024 / 1024,
                Runtime.getRuntime().availableProcessors(),
                new Date()
        );
    }

    /**
     * 获取应用配置
     */
    private String getAppConfig() {
        return "{\n" +
               "  \"app\": {\n" +
               "    \"name\": \"Spring Boot MCP Server\",\n" +
               "    \"version\": \"1.0.0\",\n" +
               "    \"protocol\": \"MCP 2024-11-05\"\n" +
               "  },\n" +
               "  \"server\": {\n" +
               "    \"port\": 9999,\n" +
               "    \"contextPath\": \"/mcp\"\n" +
               "  },\n" +
               "  \"features\": {\n" +
               "    \"tools\": true,\n" +
               "    \"resources\": true,\n" +
               "    \"prompts\": true\n" +
               "  },\n" +
               "  \"availableTools\": [\n" +
               "    \"currentMcpProject\",\n" +
               "    \"mcpProjectList\",\n" +
               "    \"activeMcpProject\",\n" +
               "    \"initMcpProject\",\n" +
               "    \"showTables\",\n" +
               "    \"showTableStructure\",\n" +
               "    \"showTableData\",\n" +
               "    \"querySql\",\n" +
               "    \"excuteSql\",\n" +
               "    \"createApi\",\n" +
               "    \"testApi\",\n" +
               "    \"showApis\",\n" +
               "    \"showApiByPath\"\n" +
               "  ]\n" +
               "}\n";
    }

    /**
     * 获取帮助指南
     */
    private String getHelpGuide() {
        return "# MCP 服务器使用指南\n\n" +
               "## 概述\n" +
               "这是一个基于 Spring Boot 实现的 Model Context Protocol (MCP) 服务器，专注于数据库操作和 API 接口管理。\n\n" +
               "## 可用工具 (Tools)\n\n" +
               "### MCP 项目管理工具（首次使用必读）\n" +
               "- `currentMcpProject`: 查看当前激活的MCP项目（**首次使用时应先调用此接口**）\n" +
               "- `mcpProjectList`: 查看所有已创建的MCP项目列表\n" +
               "- `activeMcpProject`: 激活指定的MCP项目（需要参数 projectId）\n" +
               "- `initMcpProject`: 初始化新的MCP项目\n" +
               "  - projectName: 项目名称（纯中文，如：学生管理系统）\n" +
               "  - projectRootPath: 项目根路径/接口前缀（如：/studentManageSystem）\n" +
               "  - projectDescribe: 项目描述（少于255字符）\n\n" +
               "### 数据库工具\n" +
               "- `showTables`: 查看当前库所有的数据表\n" +
               "- `showTableStructure`: 查看指定表结构（需要参数 tableName）\n" +
               "- `showTableData`: 查看指定表的数据内容（需要参数 tableName）\n" +
               "- `querySql`: 执行查询SQL语句（需要参数 sql）\n" +
               "- `excuteSql`: 执行SQL语句如INSERT/UPDATE/DELETE（需要参数 sql）\n\n" +
               "### API 管理工具\n" +
               "- `showApis`: 查看所有已创建的API接口列表\n" +
               "- `showApiByPath`: 按路径查询API接口详细信息（需要参数 apiPath）\n" +
               "- `createApi`: 生成或更新后端接口（如果apiPath已存在则覆盖原接口）\n" +
               "  - apiName: 接口名称\n" +
               "  - apiPath: 接口路径\n" +
               "  - apiMethod: GET 或 POST\n" +
               "  - apiParams: 入参示例\n" +
               "  - apiScript: Magic-API 脚本\n" +
               "- `testApi`: 测试API接口\n" +
               "  - apiPath: 接口路径\n" +
               "  - apiMethod: GET 或 POST\n" +
               "  - apiParams: 测试参数\n\n" +
               "## 可用资源 (Resources)\n\n" +
               "- `resource://doc/magic-api-script`: **Magic-API 脚本编写规范**（重要！创建接口时必读）\n" +
               "- `resource://system/info`: 系统信息\n" +
               "- `resource://config/app`: 应用配置\n" +
               "- `resource://help/guide`: 使用指南（本文档）\n\n" +
               "## 使用流程\n\n" +
               "### 0. 初始化/激活 MCP 项目（首次使用必做）\n" +
               "```\n" +
               "1. 调用 currentMcpProject 查看当前激活的项目\n" +
               "2. 如果未激活项目，调用 mcpProjectList 查看已有项目列表\n" +
               "3. 如果有匹配项目，调用 activeMcpProject 激活该项目\n" +
               "4. 如果无匹配项目，调用 initMcpProject 创建新项目\n" +
               "```\n\n" +
               "### 1. 查看数据库结构\n" +
               "```\n" +
               "1. 调用 showTables 查看所有表\n" +
               "2. 调用 showTableStructure 查看具体表结构\n" +
               "3. 调用 showTableData 查看表中的数据\n" +
               "```\n\n" +
               "### 2. 执行数据库操作\n" +
               "```\n" +
               "1. 使用 querySql 执行 SELECT 查询\n" +
               "2. 使用 excuteSql 执行 INSERT/UPDATE/DELETE\n" +
               "```\n\n" +
               "### 3. 管理 API 接口\n" +
               "```\n" +
               "1. 调用 showApis 查看所有已创建的接口\n" +
               "2. 调用 showApiByPath 查看指定接口详情\n" +
               "```\n\n" +
               "### 4. 创建/更新 API 接口\n" +
               "```\n" +
               "1. 首先阅读 resource://doc/magic-api-script 学习脚本规范\n" +
               "2. 调用 createApi 创建接口（如果路径已存在则更新）\n" +
               "3. 调用 testApi 测试接口\n" +
               "```\n\n" +
               "## API 端点\n" +
               "- GET/POST `/mcp/sse`: SSE 连接端点\n" +
               "- POST `/mcp/message`: JSON-RPC 消息端点\n" +
               "- GET `/mcp/health`: 健康检查\n\n" +
               "## 配置 Cursor\n" +
               "在 Cursor 的配置文件中添加：\n" +
               "```json\n" +
               "{\n" +
               "  \"mcpServers\": {\n" +
               "    \"magic-api-mcp\": {\n" +
               "      \"url\": \"http://localhost:9999/mcp/sse\",\n" +
               "      \"type\": \"sse\"\n" +
               "    }\n" +
               "  }\n" +
               "}\n" +
               "```\n";
    }
}
