package com.example.magicapi.controller;

import com.example.magicapi.mcp.model.McpError;
import com.example.magicapi.mcp.model.McpRequest;
import com.example.magicapi.mcp.model.McpResponse;
import com.example.magicapi.mcp.service.McpService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP 协议控制器
 * 处理 HTTP 和 SSE 请求
 */
@Slf4j
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class McpController {

    private final McpService mcpService;
    private final ObjectMapper objectMapper;

    // 存储 SSE 连接
    private final Map<String, SseEmitter> sseConnections = new ConcurrentHashMap<>();

    /**
     * SSE 端点 - 用于建立长连接 (GET 请求)
     */
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sseEndpointGet(@RequestHeader(value = "Authorization", required = false) String auth) {
        log.info("新的 SSE 连接请求 (GET)");

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        String connectionId = generateConnectionId();
        sseConnections.put(connectionId, emitter);

        // 连接关闭时的清理
        emitter.onCompletion(() -> {
            log.info("SSE 连接完成: {}", connectionId);
            sseConnections.remove(connectionId);
        });

        emitter.onTimeout(() -> {
            log.warn("SSE 连接超时: {}", connectionId);
            sseConnections.remove(connectionId);
        });

        emitter.onError((ex) -> {
            log.error("SSE 连接错误: {}", connectionId, ex);
            sseConnections.remove(connectionId);
        });

            // 发送服务器初始化响应
            try {
                McpRequest initRequest = new McpRequest();
                initRequest.setJsonrpc("2.0");
                initRequest.setId(1);
                initRequest.setMethod("initialize");
                McpResponse initResponse = mcpService.handleInitialize(initRequest);
                sendSseMessage(emitter, initResponse);
            } catch (Exception e) {
                log.error("发送初始化消息失败", e);
            }

        return emitter;
    }

    /**
     * SSE 端点 - 支持 POST 请求 (streamableHttp)
     * 当客户端通过 POST 请求时，也返回 SSE 流
     */
    @PostMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sseEndpointPost(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody(required = false) String requestBody) {
        log.info("新的 SSE 连接请求 (POST), body: {}", requestBody);

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        String connectionId = generateConnectionId();
        sseConnections.put(connectionId, emitter);

        // 连接关闭时的清理
        emitter.onCompletion(() -> {
            log.info("SSE 连接完成: {}", connectionId);
            sseConnections.remove(connectionId);
        });

        emitter.onTimeout(() -> {
            log.warn("SSE 连接超时: {}", connectionId);
            sseConnections.remove(connectionId);
        });

        emitter.onError((ex) -> {
            log.error("SSE 连接错误: {}", connectionId, ex);
            sseConnections.remove(connectionId);
        });

        // 如果请求体包含 JSON-RPC 消息，处理它
        if (requestBody != null && !requestBody.trim().isEmpty()) {
            try {
                McpRequest request = objectMapper.readValue(requestBody, McpRequest.class);
                if (request != null) {
                    McpResponse response = mcpService.handleRequest(request);
                    sendSseMessage(emitter, response);
                }
            } catch (Exception e) {
                log.warn("解析 POST 请求体失败，发送默认初始化响应: {}", e.getMessage());
                // 如果解析失败，发送默认初始化响应
                sendDefaultInitResponse(emitter);
            }
        } else {
            // 没有请求体，发送默认初始化响应
            sendDefaultInitResponse(emitter);
        }

        return emitter;
    }

    /**
     * 发送默认初始化响应
     */
    private void sendDefaultInitResponse(SseEmitter emitter) {
        try {
            McpRequest initRequest = new McpRequest();
            initRequest.setJsonrpc("2.0");
            initRequest.setId(1);
            initRequest.setMethod("initialize");
            McpResponse initResponse = mcpService.handleInitialize(initRequest);
            sendSseMessage(emitter, initResponse);
        } catch (Exception e) {
            log.error("发送初始化消息失败", e);
        }
    }

    /**
     * HTTP POST 端点 - 处理 JSON-RPC 消息
     */
    @PostMapping("/message")
    public ResponseEntity<McpResponse> handleMessage(@RequestBody McpRequest request) {
        log.info("收到 MCP 请求: method={}, id={}", request.getMethod(), request.getId());

        try {
            McpResponse response = mcpService.handleRequest(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("处理 MCP 请求失败", e);
            McpResponse errorResponse = new McpResponse();
            errorResponse.setJsonrpc("2.0");
            errorResponse.setId(request.getId());

            McpError error = new McpError();
            error.setCode(-32000);
            error.setMessage("Internal error: " + e.getMessage());
            errorResponse.setError(error);

            return ResponseEntity.ok(errorResponse);
        }
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "MCP Server");
        response.put("connections", sseConnections.size());
        return ResponseEntity.ok(response);
    }

    /**
     * 发送 SSE 消息
     * 注意：SseEmitter 会自动添加 "data: " 前缀，所以直接发送 JSON 字符串即可
     */
    private void sendSseMessage(SseEmitter emitter, McpResponse response) {
        try {
            String json = objectMapper.writeValueAsString(response);
            // SseEmitter 会自动添加 "data: " 前缀和换行符
            emitter.send(SseEmitter.event()
                    .name("message")
                    .data(json));
            log.debug("发送 SSE 消息: {}", json);
        } catch (IOException e) {
            log.error("发送 SSE 消息失败", e);
            emitter.completeWithError(e);
        }
    }

    /**
     * 生成连接 ID
     */
    private String generateConnectionId() {
        return "conn_" + System.currentTimeMillis() + "_" + Thread.currentThread().getId();
    }
}

