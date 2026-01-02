package com.example.magicapi.controller;

import com.example.magicapi.base.WrapMapper;
import com.example.magicapi.base.Wrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 示例Controller - 展示Swagger集成
 * 
 * @author Magic API Demo
 * @since 1.0.0
 */
@RestController
@RequestMapping("/demo")
@Api(tags = "演示接口", description = "Magic API演示项目示例接口")
public class DemoController {

    /**
     * 获取系统信息
     */
    @GetMapping("/info")
    @ApiOperation(value = "获取系统信息", notes = "返回系统基本信息和Magic API状态")
    public Wrapper<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("project", "Magic API Demo");
        info.put("version", "1.0.0");
        info.put("description", "基于Magic API框架的快速开发演示项目");
        info.put("magicApiEnabled", true);
        info.put("swaggerEnabled", true);
        info.put("timestamp", System.currentTimeMillis());
        
        return WrapMapper.ok(info);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    @ApiOperation(value = "健康检查", notes = "检查系统运行状态")
    public Wrapper<String> healthCheck() {
        return WrapMapper.ok("系统运行正常");
    }

    /**
     * 测试接口
     */
    @PostMapping("/test")
    @ApiOperation(value = "测试接口", notes = "用于测试的示例接口")
    public Wrapper<Map<String, Object>> test(
            @ApiParam(value = "测试参数", required = true) @RequestParam String param,
            @ApiParam(value = "可选参数") @RequestParam(required = false) String optional) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("receivedParam", param);
        result.put("receivedOptional", optional);
        result.put("message", "测试成功");
        result.put("timestamp", System.currentTimeMillis());
        
        return WrapMapper.ok(result);
    }

    /**
     * 获取Magic API管理界面地址
     */
    @GetMapping("/magic-api-url")
    @ApiOperation(value = "获取Magic API管理界面地址", notes = "返回Magic API管理界面的访问地址")
    public Wrapper<Map<String, String>> getMagicApiUrl() {
        Map<String, String> urls = new HashMap<>();
        urls.put("magicApiWeb", "http://localhost:9999/api/web/index.html");
        urls.put("swaggerDoc", "http://localhost:9999/swagger-ui/index.html");
        urls.put("apiDoc", "http://localhost:9999/v2/api-docs");
        
        return WrapMapper.ok(urls);
    }
}