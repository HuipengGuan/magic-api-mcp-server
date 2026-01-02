package com.example.magicapi.mcp.service;

import com.example.magicapi.mcp.model.Content;
import com.example.magicapi.mcp.model.Tool;
import com.example.magicapi.mcp.model.ToolCallResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.ssssssss.magicapi.core.service.MagicAPIService;

import java.util.*;

/**
 * 工具服务实现
 * 提供 MCP 工具和工具调用逻辑
 */
@Slf4j
@Service
public class ToolService {

    @Autowired
    MagicAPIService magicAPIService;

    @Autowired
    ObjectMapper objectMapper;

    private final Map<String, Tool> tools = new HashMap<>();

    public ToolService() {
        initializeTools();
    }

    /**
     * 初始化工具列表
     */
    private void initializeTools() {
        // 工具 1: showTables - 查看当前库所有的数据表
        Map<String, Object> showTablesSchema = new HashMap<>();
        showTablesSchema.put("type", "object");
        showTablesSchema.put("properties", new HashMap<>());
        showTablesSchema.put("required", new ArrayList<>());

        tools.put("showTables", Tool.builder()
                .name("showTables")
                .description("查看当前库所有的数据表")
                .inputSchema(showTablesSchema)
                .build());

        // 工具 2: showTableStructure - 查看指定表结构
        Map<String, Object> showTableStructureProperties = new HashMap<>();
        Map<String, Object> tableNameProp = new HashMap<>();
        tableNameProp.put("type", "string");
        tableNameProp.put("description", "要查看结构的表名");
        showTableStructureProperties.put("tableName", tableNameProp);

        Map<String, Object> showTableStructureSchema = new HashMap<>();
        showTableStructureSchema.put("type", "object");
        showTableStructureSchema.put("properties", showTableStructureProperties);
        showTableStructureSchema.put("required", Arrays.asList("tableName"));

        tools.put("showTableStructure", Tool.builder()
                .name("showTableStructure")
                .description("查看指定表结构，返回 CREATE TABLE 语句")
                .inputSchema(showTableStructureSchema)
                .build());

        // 工具 3: querySql - 执行查询sql语句
        Map<String, Object> querySqlProperties = new HashMap<>();
        Map<String, Object> querySqlProp = new HashMap<>();
        querySqlProp.put("type", "string");
        querySqlProp.put("description", "要执行的查询SQL语句（SELECT语句）");
        querySqlProperties.put("sql", querySqlProp);

        Map<String, Object> querySqlSchema = new HashMap<>();
        querySqlSchema.put("type", "object");
        querySqlSchema.put("properties", querySqlProperties);
        querySqlSchema.put("required", Arrays.asList("sql"));

        tools.put("querySql", Tool.builder()
                .name("querySql")
                .description("执行查询SQL语句，返回查询结果列表")
                .inputSchema(querySqlSchema)
                .build());

        // 工具 4: excuteSql - 执行sql语句
        Map<String, Object> excuteSqlProperties = new HashMap<>();
        Map<String, Object> excuteSqlProp = new HashMap<>();
        excuteSqlProp.put("type", "string");
        excuteSqlProp.put("description", "要执行的SQL语句（INSERT/UPDATE/DELETE等）");
        excuteSqlProperties.put("sql", excuteSqlProp);

        Map<String, Object> excuteSqlSchema = new HashMap<>();
        excuteSqlSchema.put("type", "object");
        excuteSqlSchema.put("properties", excuteSqlProperties);
        excuteSqlSchema.put("required", Arrays.asList("sql"));

        tools.put("excuteSql", Tool.builder()
                .name("excuteSql")
                .description("执行SQL语句（INSERT/UPDATE/DELETE等），返回被更新的行数")
                .inputSchema(excuteSqlSchema)
                .build());

        // 工具 5: createApi - 生成后端接口
        Map<String, Object> createApiProperties = new HashMap<>();

        Map<String, Object> apiNameProp = new HashMap<>();
        apiNameProp.put("type", "string");
        apiNameProp.put("description", "【设计】根据现有列表的命名规则，推断新接口的完整名称（如\"1.2.1权限管理-权限列表\"）。首次设计时必须提供。");
        createApiProperties.put("apiName", apiNameProp);

        Map<String, Object> apiPathProp = new HashMap<>();
        apiPathProp.put("type", "string");
        apiPathProp.put("description", "【设计】根据模块和功能，设计RESTful风格的路径（如\"/auth/list\"）。");
        createApiProperties.put("apiPath", apiPathProp);

        Map<String, Object> apiMethodProp = new HashMap<>();
        apiMethodProp.put("type", "string");
        apiMethodProp.put("description", "【设计】只能为\"GET\"或\"POST\"。选择依据：查询用GET，创建/更新/复杂查询用POST。");
        apiMethodProp.put("enum", Arrays.asList("GET", "POST"));
        createApiProperties.put("apiMethod", apiMethodProp);

        Map<String, Object> apiParamsProp = new HashMap<>();
        apiParamsProp.put("type", "object");
        apiParamsProp.put("description", "【设计/示例】根据需求设计的JSON格式入参示例。键名需明确，值用示例数据填充。");
        createApiProperties.put("apiParams", apiParamsProp);

        Map<String, Object> apiScriptProp = new HashMap<>();
        apiScriptProp.put("type", "string");
        apiScriptProp.put("description", "【实现】使用Magic-API脚本语言编写核心逻辑。必须严格遵循规范。");
        createApiProperties.put("apiScript", apiScriptProp);

        Map<String, Object> createApiSchema = new HashMap<>();
        createApiSchema.put("type", "object");
        createApiSchema.put("properties", createApiProperties);
        createApiSchema.put("required", Arrays.asList("apiName", "apiPath", "apiMethod", "apiScript"));

        tools.put("createApi", Tool.builder()
                .name("createApi")
                .description("生成或更新后端接口，使用Magic-API创建新的API接口并返回测试结果。如果apiPath已存在，则会覆盖原有接口（可用于更新接口）")
                .inputSchema(createApiSchema)
                .build());

        // 工具 6: testApi - 测试api接口
        Map<String, Object> testApiProperties = new HashMap<>();

        Map<String, Object> testApiPathProp = new HashMap<>();
        testApiPathProp.put("type", "string");
        testApiPathProp.put("description", "根据模块和功能，设计RESTful风格的路径（如\"/auth/list\"）。");
        testApiProperties.put("apiPath", testApiPathProp);

        Map<String, Object> testApiMethodProp = new HashMap<>();
        testApiMethodProp.put("type", "string");
        testApiMethodProp.put("description", "只能为\"GET\"或\"POST\"。选择依据：查询用GET，创建/更新/复杂查询用POST。");
        testApiMethodProp.put("enum", Arrays.asList("GET", "POST"));
        testApiProperties.put("apiMethod", testApiMethodProp);

        Map<String, Object> testApiParamsProp = new HashMap<>();
        testApiParamsProp.put("type", "object");
        testApiParamsProp.put("description", "根据需求设计的JSON格式入参示例。键名需明确，值用示例数据填充。");
        testApiProperties.put("apiParams", testApiParamsProp);

        Map<String, Object> testApiSchema = new HashMap<>();
        testApiSchema.put("type", "object");
        testApiSchema.put("properties", testApiProperties);
        testApiSchema.put("required", Arrays.asList("apiPath", "apiMethod"));

        tools.put("testApi", Tool.builder()
                .name("testApi")
                .description("测试API接口，发送请求并返回测试结果")
                .inputSchema(testApiSchema)
                .build());

        // 工具 7: showApis - 查看所有API接口列表
        Map<String, Object> showApisSchema = new HashMap<>();
        showApisSchema.put("type", "object");
        showApisSchema.put("properties", new HashMap<>());
        showApisSchema.put("required", new ArrayList<>());

        tools.put("showApis", Tool.builder()
                .name("showApis")
                .description("查看所有已创建的API接口列表，返回接口名称、路径、方法等信息")
                .inputSchema(showApisSchema)
                .build());

        // 工具 8: showApiByPath - 按路径查询API接口信息
        Map<String, Object> showApiByPathProperties = new HashMap<>();
        Map<String, Object> apiPathQueryProp = new HashMap<>();
        apiPathQueryProp.put("type", "string");
        apiPathQueryProp.put("description", "要查询的API接口路径（如\"/mcpServers/showApiByPath\"）");
        showApiByPathProperties.put("apiPath", apiPathQueryProp);

        Map<String, Object> showApiByPathSchema = new HashMap<>();
        showApiByPathSchema.put("type", "object");
        showApiByPathSchema.put("properties", showApiByPathProperties);
        showApiByPathSchema.put("required", Arrays.asList("apiPath"));

        tools.put("showApiByPath", Tool.builder()
                .name("showApiByPath")
                .description("按路径查询API接口详细信息，包括接口名称、路径、方法、脚本内容等")
                .inputSchema(showApiByPathSchema)
                .build());

        // 工具 9: showTableData - 查看指定表数据
        Map<String, Object> showTableDataProperties = new HashMap<>();
        Map<String, Object> tableNameDataProp = new HashMap<>();
        tableNameDataProp.put("type", "string");
        tableNameDataProp.put("description", "要查看数据的表名（如\"sys_user\"）");
        showTableDataProperties.put("tableName", tableNameDataProp);

        Map<String, Object> showTableDataSchema = new HashMap<>();
        showTableDataSchema.put("type", "object");
        showTableDataSchema.put("properties", showTableDataProperties);
        showTableDataSchema.put("required", Arrays.asList("tableName"));

        tools.put("showTableData", Tool.builder()
                .name("showTableData")
                .description("查看指定表的数据内容，返回表中所有记录")
                .inputSchema(showTableDataSchema)
                .build());

        // 工具 10: currentMcpProject - 查看当前激活的MCP项目
        Map<String, Object> currentMcpProjectSchema = new HashMap<>();
        currentMcpProjectSchema.put("type", "object");
        currentMcpProjectSchema.put("properties", new HashMap<>());
        currentMcpProjectSchema.put("required", new ArrayList<>());

        tools.put("currentMcpProject", Tool.builder()
                .name("currentMcpProject")
                .description("查看当前激活的MCP项目信息。首次使用MCP工具时应先调用此接口确认项目状态。返回项目ID、名称、根路径、激活状态和描述等信息")
                .inputSchema(currentMcpProjectSchema)
                .build());

        // 工具 11: mcpProjectList - 查看所有MCP项目列表
        Map<String, Object> mcpProjectListSchema = new HashMap<>();
        mcpProjectListSchema.put("type", "object");
        mcpProjectListSchema.put("properties", new HashMap<>());
        mcpProjectListSchema.put("required", new ArrayList<>());

        tools.put("mcpProjectList", Tool.builder()
                .name("mcpProjectList")
                .description("查看所有已创建的MCP项目列表。当当前未激活项目时，可通过此接口查看已有项目并选择激活")
                .inputSchema(mcpProjectListSchema)
                .build());

        // 工具 12: activeMcpProject - 激活指定的MCP项目
        Map<String, Object> activeMcpProjectProperties = new HashMap<>();
        Map<String, Object> projectIdProp = new HashMap<>();
        projectIdProp.put("type", "integer");
        projectIdProp.put("description", "要激活的项目ID，从项目列表中获取");
        activeMcpProjectProperties.put("projectId", projectIdProp);

        Map<String, Object> activeMcpProjectSchema = new HashMap<>();
        activeMcpProjectSchema.put("type", "object");
        activeMcpProjectSchema.put("properties", activeMcpProjectProperties);
        activeMcpProjectSchema.put("required", Arrays.asList("projectId"));

        tools.put("activeMcpProject", Tool.builder()
                .name("activeMcpProject")
                .description("激活指定的MCP项目以继续上次未完成的工作。需提供项目ID（从mcpProjectList获取）")
                .inputSchema(activeMcpProjectSchema)
                .build());

        // 工具 13: initMcpProject - 初始化新的MCP项目
        Map<String, Object> initMcpProjectProperties = new HashMap<>();

        Map<String, Object> projectNameProp = new HashMap<>();
        projectNameProp.put("type", "string");
        projectNameProp.put("description", "项目名称，不能包含特殊字符，一般使用纯中文，如：学生管理系统。注意不要和其他项目重名");
        initMcpProjectProperties.put("projectName", projectNameProp);

        Map<String, Object> projectRootPathProp = new HashMap<>();
        projectRootPathProp.put("type", "string");
        projectRootPathProp.put("description", "项目根路径，也用于项目接口前缀，如：/studentManageSystem");
        initMcpProjectProperties.put("projectRootPath", projectRootPathProp);

        Map<String, Object> projectDescribeProp = new HashMap<>();
        projectDescribeProp.put("type", "string");
        projectDescribeProp.put("description", "项目描述，可以辅助判断是否是某个已创建的MCP项目，字符数少于255");
        initMcpProjectProperties.put("projectDescribe", projectDescribeProp);

        Map<String, Object> initMcpProjectSchema = new HashMap<>();
        initMcpProjectSchema.put("type", "object");
        initMcpProjectSchema.put("properties", initMcpProjectProperties);
        initMcpProjectSchema.put("required", Arrays.asList("projectName", "projectRootPath", "projectDescribe"));

        tools.put("initMcpProject", Tool.builder()
                .name("initMcpProject")
                .description("初始化一个新的MCP项目。当项目列表中没有匹配的项目时使用此工具创建新项目")
                .inputSchema(initMcpProjectSchema)
                .build());
    }

    /**
     * 列出所有可用工具
     */
    public List<Tool> listTools() {
        return new ArrayList<>(tools.values());
    }

    /**
     * 调用工具
     */
    public ToolCallResult callTool(String toolName, Map<String, Object> arguments) {
        log.info("调用工具: {}, 参数: {}", toolName, arguments);

        Tool tool = tools.get(toolName);
        if (tool == null) {
            List<Content> contentList = new ArrayList<>();
            contentList.add(Content.builder()
                    .type("text")
                    .text("错误: 工具 '" + toolName + "' 不存在")
                    .build());
            return ToolCallResult.builder()
                    .content(contentList)
                    .isError(true)
                    .build();
        }

        try {
            String result = executeTool(toolName, arguments);
            List<Content> contentList = new ArrayList<>();
            contentList.add(Content.builder()
                    .type("text")
                    .text(result)
                    .build());
            return ToolCallResult.builder()
                    .content(contentList)
                    .isError(false)
                    .build();
        } catch (Exception e) {
            log.error("工具执行失败: {}", toolName, e);
            List<Content> contentList = new ArrayList<>();
            contentList.add(Content.builder()
                    .type("text")
                    .text("错误: " + e.getMessage())
                    .build());
            return ToolCallResult.builder()
                    .content(contentList)
                    .isError(true)
                    .build();
        }
    }

    /**
     * 执行工具逻辑
     */
    private String executeTool(String toolName, Map<String, Object> arguments) {
        switch (toolName) {
            case "showTables":
                return executeShowTables();
            case "showTableStructure":
                return executeShowTableStructure(arguments);
            case "querySql":
                return executeQuerySql(arguments);
            case "excuteSql":
                return executeExcuteSql(arguments);
            case "createApi":
                return executeCreateApi(arguments);
            case "testApi":
                return executeTestApi(arguments);
            case "showApis":
                return executeShowApis();
            case "showApiByPath":
                return executeShowApiByPath(arguments);
            case "showTableData":
                return executeShowTableData(arguments);
            case "currentMcpProject":
                return executeCurrentMcpProject();
            case "mcpProjectList":
                return executeMcpProjectList();
            case "activeMcpProject":
                return executeActiveMcpProject(arguments);
            case "initMcpProject":
                return executeInitMcpProject(arguments);
            default:
                throw new IllegalArgumentException("未知的工具: " + toolName);
        }
    }

    /**
     * 执行 showTables - 查看当前库所有的数据表
     */
    private String executeShowTables() {
        try {
            Object result = magicAPIService.call("get", "/mcpServers/showTables", new HashMap<>());
            return formatResult("数据表列表", result);
        } catch (Exception e) {
            log.error("执行 showTables 失败", e);
            throw new RuntimeException("查询数据表失败: " + e.getMessage());
        }
    }

    /**
     * 执行 showTableStructure - 查看指定表结构
     */
    private String executeShowTableStructure(Map<String, Object> arguments) {
        String tableName = (String) arguments.get("tableName");
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 tableName 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("tableName", tableName);
            Object result = magicAPIService.call("get", "/mcpServers/showTableStructure", params);
            return formatResult("表结构 - " + tableName, result);
        } catch (Exception e) {
            log.error("执行 showTableStructure 失败", e);
            throw new RuntimeException("查询表结构失败: " + e.getMessage());
        }
    }

    /**
     * 执行 querySql - 执行查询sql语句
     */
    private String executeQuerySql(Map<String, Object> arguments) {
        String sql = (String) arguments.get("sql");
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 sql 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("sql", sql);
            Object result = magicAPIService.call("post", "/mcpServers/querySql", params);
            return formatResult("查询结果", result);
        } catch (Exception e) {
            log.error("执行 querySql 失败", e);
            throw new RuntimeException("执行查询SQL失败: " + e.getMessage());
        }
    }

    /**
     * 执行 excuteSql - 执行sql语句
     */
    private String executeExcuteSql(Map<String, Object> arguments) {
        String sql = (String) arguments.get("sql");
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 sql 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("sql", sql);
            Object result = magicAPIService.call("post", "/mcpServers/excuteSql", params);
            return formatResult("执行结果", result);
        } catch (Exception e) {
            log.error("执行 excuteSql 失败", e);
            throw new RuntimeException("执行SQL失败: " + e.getMessage());
        }
    }

    /**
     * 执行 createApi - 生成后端接口
     */
    private String executeCreateApi(Map<String, Object> arguments) {
        String apiName = (String) arguments.get("apiName");
        String apiPath = (String) arguments.get("apiPath");
        String apiMethod = (String) arguments.get("apiMethod");
        String apiScript = (String) arguments.get("apiScript");

        if (apiName == null || apiName.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiName 是必需的");
        }
        if (apiPath == null || apiPath.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiPath 是必需的");
        }
        if (apiMethod == null || apiMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiMethod 是必需的");
        }
        if (apiScript == null || apiScript.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiScript 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("apiName", apiName);
            params.put("apiPath", apiPath);
            params.put("apiMethod", apiMethod.toUpperCase());
            params.put("apiParams", arguments.getOrDefault("apiParams", new HashMap<>()));
            params.put("apiScript", apiScript);

            Object result = magicAPIService.call("post", "/mcpServers/generateAPI", params);
            return formatResult("接口创建结果 - " + apiName, result);
        } catch (Exception e) {
            log.error("执行 createApi 失败", e);
            throw new RuntimeException("创建接口失败: " + e.getMessage());
        }
    }

    /**
     * 执行 testApi - 测试api接口
     */
    private String executeTestApi(Map<String, Object> arguments) {
        String apiPath = (String) arguments.get("apiPath");
        String apiMethod = (String) arguments.get("apiMethod");

        if (apiPath == null || apiPath.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiPath 是必需的");
        }
        if (apiMethod == null || apiMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiMethod 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("apiPath", apiPath);
            params.put("apiMethod", apiMethod.toUpperCase());
            params.put("apiParams", arguments.getOrDefault("apiParams", new HashMap<>()));

            Object result = magicAPIService.call("post", "/mcpServers/testApi", params);
            return formatResult("接口测试结果 - " + apiPath, result);
        } catch (Exception e) {
            log.error("执行 testApi 失败", e);
            throw new RuntimeException("测试接口失败: " + e.getMessage());
        }
    }

    /**
     * 执行 showApis - 查看所有API接口列表
     */
    private String executeShowApis() {
        try {
            Object result = magicAPIService.call("get", "/mcpServers/showApis", new HashMap<>());
            return formatResult("API接口列表", result);
        } catch (Exception e) {
            log.error("执行 showApis 失败", e);
            throw new RuntimeException("查询API接口列表失败: " + e.getMessage());
        }
    }

    /**
     * 执行 showApiByPath - 按路径查询API接口信息
     */
    private String executeShowApiByPath(Map<String, Object> arguments) {
        String apiPath = (String) arguments.get("apiPath");
        if (apiPath == null || apiPath.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 apiPath 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("apiPath", apiPath);
            Object result = magicAPIService.call("get", "/mcpServers/showApiByPath", params);
            return formatResult("API接口信息 - " + apiPath, result);
        } catch (Exception e) {
            log.error("执行 showApiByPath 失败", e);
            throw new RuntimeException("查询API接口信息失败: " + e.getMessage());
        }
    }

    /**
     * 执行 showTableData - 查看指定表数据
     */
    private String executeShowTableData(Map<String, Object> arguments) {
        String tableName = (String) arguments.get("tableName");
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 tableName 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("tableName", tableName);
            Object result = magicAPIService.call("get", "/mcpServers/showTableData", params);
            return formatResult("表数据 - " + tableName, result);
        } catch (Exception e) {
            log.error("执行 showTableData 失败", e);
            throw new RuntimeException("查询表数据失败: " + e.getMessage());
        }
    }

    /**
     * 执行 currentMcpProject - 查看当前激活的MCP项目
     */
    private String executeCurrentMcpProject() {
        try {
            Object result = magicAPIService.call("get", "/mcpServers/currentMcpProject", new HashMap<>());
            return formatResult("当前MCP项目", result);
        } catch (Exception e) {
            log.error("执行 currentMcpProject 失败", e);
            throw new RuntimeException("查询当前MCP项目失败: " + e.getMessage());
        }
    }

    /**
     * 执行 mcpProjectList - 查看所有MCP项目列表
     */
    private String executeMcpProjectList() {
        try {
            Object result = magicAPIService.call("get", "/mcpServers/mcpProjectList", new HashMap<>());
            return formatResult("MCP项目列表", result);
        } catch (Exception e) {
            log.error("执行 mcpProjectList 失败", e);
            throw new RuntimeException("查询MCP项目列表失败: " + e.getMessage());
        }
    }

    /**
     * 执行 activeMcpProject - 激活指定的MCP项目
     */
    private String executeActiveMcpProject(Map<String, Object> arguments) {
        Object projectIdObj = arguments.get("projectId");
        if (projectIdObj == null) {
            throw new IllegalArgumentException("参数 projectId 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("projectId", projectIdObj);
            Object result = magicAPIService.call("get", "/mcpServers/activeMcpProject", params);
            return formatResult("激活MCP项目", result);
        } catch (Exception e) {
            log.error("执行 activeMcpProject 失败", e);
            throw new RuntimeException("激活MCP项目失败: " + e.getMessage());
        }
    }

    /**
     * 执行 initMcpProject - 初始化新的MCP项目
     */
    private String executeInitMcpProject(Map<String, Object> arguments) {
        String projectName = (String) arguments.get("projectName");
        String projectRootPath = (String) arguments.get("projectRootPath");
        String projectDescribe = (String) arguments.get("projectDescribe");

        if (projectName == null || projectName.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 projectName 是必需的");
        }
        if (projectRootPath == null || projectRootPath.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 projectRootPath 是必需的");
        }
        if (projectDescribe == null || projectDescribe.trim().isEmpty()) {
            throw new IllegalArgumentException("参数 projectDescribe 是必需的");
        }

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("projectName", projectName);
            params.put("projectRootPath", projectRootPath);
            params.put("projectDescribe", projectDescribe);
            Object result = magicAPIService.call("get", "/mcpServers/initMcpProject", params);
            return formatResult("初始化MCP项目 - " + projectName, result);
        } catch (Exception e) {
            log.error("执行 initMcpProject 失败", e);
            throw new RuntimeException("初始化MCP项目失败: " + e.getMessage());
        }
    }

    /**
     * 格式化结果输出
     */
    private String formatResult(String title, Object result) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append(title).append("\n");
        sb.append("========================================\n\n");

        try {
            if (result == null) {
                sb.append("(无返回数据)\n");
            } else if (result instanceof String) {
                sb.append(result).append("\n");
            } else {
                // 格式化 JSON 输出
                String jsonResult = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
                sb.append(jsonResult).append("\n");
            }
        } catch (Exception e) {
            sb.append(result.toString()).append("\n");
        }

        sb.append("\n========================================\n");
        return sb.toString();
    }
}
