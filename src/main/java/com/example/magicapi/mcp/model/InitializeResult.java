package com.example.magicapi.mcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Initialize 方法响应结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InitializeResult {
    /**
     * 协议版本
     */
    private String protocolVersion;

    /**
     * 服务器能力
     */
    private Map<String, Object> capabilities;

    /**
     * 服务器信息
     */
    private ServerInfo serverInfo;
}

