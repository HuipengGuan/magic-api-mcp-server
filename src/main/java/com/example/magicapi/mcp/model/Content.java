package com.example.magicapi.mcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 内容项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Content {
    /**
     * 内容类型：text, image, resource
     */
    private String type;

    /**
     * 文本内容（type 为 text 时）
     */
    private String text;

    /**
     * 数据（type 为 image 时）
     */
    private String data;

    /**
     * MIME 类型（type 为 image 时）
     */
    private String mimeType;

    /**
     * URI（type 为 resource 时）
     */
    private String uri;
}

