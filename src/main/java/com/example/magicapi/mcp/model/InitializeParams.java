package com.example.magicapi.mcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Initialize 方法参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InitializeParams {
    /**
     * 协议版本
     */
    private String protocolVersion;

    /**
     * 客户端能力
     */
    private Map<String, Object> capabilities;

    /**
     * 客户端信息
     */
    private ClientInfo clientInfo;
}

