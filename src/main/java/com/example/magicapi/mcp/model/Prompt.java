package com.example.magicapi.mcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * MCP 提示模板定义
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Prompt {
    /**
     * 提示名称
     */
    private String name;

    /**
     * 提示描述
     */
    private String description;

    /**
     * 参数列表
     */
    private List<PromptArgument> arguments;
}

