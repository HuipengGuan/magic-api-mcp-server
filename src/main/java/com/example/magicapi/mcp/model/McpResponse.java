package com.example.magicapi.mcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MCP JSON-RPC 响应模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpResponse {
    /**
     * JSON-RPC 版本，固定为 "2.0"
     */
    private String jsonrpc = "2.0";

    /**
     * 请求 ID，与请求中的 ID 对应
     */
    private Object id;

    /**
     * 响应结果（成功时）
     */
    private Object result;

    /**
     * 错误信息（失败时）
     */
    private McpError error;
}

