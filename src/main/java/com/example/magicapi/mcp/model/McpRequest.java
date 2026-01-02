package com.example.magicapi.mcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * MCP JSON-RPC 请求模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpRequest {
    /**
     * JSON-RPC 版本，固定为 "2.0"
     */
    private String jsonrpc = "2.0";

    /**
     * 请求 ID，用于匹配请求和响应
     */
    private Object id;

    /**
     * 方法名称
     */
    private String method;

    /**
     * 方法参数
     */
    private Map<String, Object> params;
}

