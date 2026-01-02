package com.example.magicapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Magic API 演示项目启动类
 * 
 * @author Magic API Demo
 * @since 1.0.0
 */
@SpringBootApplication
@EnableSwagger2
public class MagicApiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MagicApiDemoApplication.class, args);
        System.out.println("********************************************");
        System.out.println("Magic API 演示项目启动成功！");
        System.out.println("访问地址：");
        System.out.println("  接口本地地址:   http://localhost:9999/");
        System.out.println("  MCP接口地址:   http://localhost:9999/mcp/sse");
        System.out.println("  Magic API管理界面:   http://localhost:9999/api/web/index.html");
        System.out.println("  Swagger文档界面:   http://localhost:9999/swagger-ui/index.html");
        System.out.println("  API文档JSON:   http://localhost:9999/v2/api-docs");
        System.out.println("  默认用户名: admin");
        System.out.println("  默认密码: 123456");
        System.out.println("********************************************");
    }
}