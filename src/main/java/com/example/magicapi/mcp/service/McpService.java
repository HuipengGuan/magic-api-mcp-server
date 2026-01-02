package com.example.magicapi.mcp.service;

import com.example.magicapi.mcp.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 协议服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class McpService {

    private final ObjectMapper objectMapper;
    private final ToolService toolService;
    private final ResourceService resourceService;
    private final PromptService promptService;

    private static final String PROTOCOL_VERSION = "2024-11-05";
    private static final String SERVER_NAME = "Spring Boot MCP Server";
    private static final String SERVER_VERSION = "1.0.0";

    /**
     * 处理 MCP 请求
     */
    public McpResponse handleRequest(McpRequest request) {
        String method = request.getMethod();
        Object id = request.getId();

        try {
            switch (method) {
                case "initialize":
                    return handleInitialize(request);
                case "tools/list":
                    return handleToolsList(id);
                case "tools/call":
                    return handleToolsCall(request);
                case "resources/list":
                    return handleResourcesList(id);
                case "resources/read":
                    return handleResourcesRead(request);
                case "prompts/list":
                    return handlePromptsList(id);
                case "prompts/get":
                    return handlePromptsGet(request);
                default:
                    return createErrorResponse(id, -32601, "Method not found: " + method);
            }
        } catch (Exception e) {
            log.error("处理请求失败: method={}", method, e);
            return createErrorResponse(id, -32000, "Internal error: " + e.getMessage());
        }
    }

    /**
     * 处理 initialize 请求
     */
    public McpResponse handleInitialize(McpRequest request) {
        Map<String, Object> capabilities = new HashMap<>();
        capabilities.put("tools", new HashMap<>());
        capabilities.put("resources", new HashMap<>());
        capabilities.put("prompts", new HashMap<>());

        ServerInfo serverInfo = new ServerInfo();
        serverInfo.setName(SERVER_NAME);
        serverInfo.setVersion(SERVER_VERSION);

        InitializeResult result = new InitializeResult();
        result.setProtocolVersion(PROTOCOL_VERSION);
        result.setCapabilities(capabilities);
        result.setServerInfo(serverInfo);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(request != null ? request.getId() : null);
        response.setResult(result);
        return response;
    }

    /**
     * 处理 tools/list 请求
     */
    private McpResponse handleToolsList(Object id) {
        List<Tool> tools = toolService.listTools();

        Map<String, Object> result = new HashMap<>();
        result.put("tools", tools);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setResult(result);
        return response;
    }

    /**
     * 处理 tools/call 请求
     */
    private McpResponse handleToolsCall(McpRequest request) {
        Object id = request.getId();
        Map<String, Object> params = request.getParams();

        if (params == null) {
            return createErrorResponse(id, -32602, "Invalid params");
        }

        String toolName = (String) params.get("name");
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) params.get("arguments");

        if (toolName == null) {
            return createErrorResponse(id, -32602, "Tool name is required");
        }

        ToolCallResult result = toolService.callTool(toolName, arguments != null ? arguments : new HashMap<>());

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setResult(result);
        return response;
    }

    /**
     * 处理 resources/list 请求
     */
    private McpResponse handleResourcesList(Object id) {
        List<Resource> resources = resourceService.listResources();

        Map<String, Object> result = new HashMap<>();
        result.put("resources", resources);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setResult(result);
        return response;
    }

    /**
     * 处理 resources/read 请求
     */
    private McpResponse handleResourcesRead(McpRequest request) {
        Object id = request.getId();
        Map<String, Object> params = request.getParams();

        if (params == null) {
            return createErrorResponse(id, -32602, "Invalid params");
        }

        String uri = (String) params.get("uri");
        if (uri == null) {
            return createErrorResponse(id, -32602, "Resource URI is required");
        }

        List<Content> contents = resourceService.readResource(uri);

        Map<String, Object> result = new HashMap<>();
        result.put("contents", contents);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setResult(result);
        return response;
    }

    /**
     * 处理 prompts/list 请求
     */
    private McpResponse handlePromptsList(Object id) {
        List<Prompt> prompts = promptService.listPrompts();

        Map<String, Object> result = new HashMap<>();
        result.put("prompts", prompts);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setResult(result);
        return response;
    }

    /**
     * 处理 prompts/get 请求
     */
    private McpResponse handlePromptsGet(McpRequest request) {
        Object id = request.getId();
        Map<String, Object> params = request.getParams();

        if (params == null) {
            return createErrorResponse(id, -32602, "Invalid params");
        }

        String promptName = (String) params.get("name");
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) params.get("arguments");

        if (promptName == null) {
            return createErrorResponse(id, -32602, "Prompt name is required");
        }

        List<Map<String, Object>> messages = promptService.getPrompt(promptName,
                arguments != null ? arguments : new HashMap<>());

        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setResult(result);
        return response;
    }

    /**
     * 创建错误响应
     */
    private McpResponse createErrorResponse(Object id, int code, String message) {
        McpError error = new McpError();
        error.setCode(code);
        error.setMessage(message);

        McpResponse response = new McpResponse();
        response.setJsonrpc("2.0");
        response.setId(id);
        response.setError(error);
        return response;
    }
}

