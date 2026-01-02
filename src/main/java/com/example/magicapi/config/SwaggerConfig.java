package com.example.magicapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Swagger 配置类
 * 
 * @author Magic API Demo
 * @since 1.0.0
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig {

    /**
     * 创建API文档
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example.magicapi"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * API文档信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Magic API 演示项目")
                .description("基于Magic API框架的快速开发演示项目API文档")
                .version("1.0.0")
                .contact(new Contact("Magic API Demo", "", "demo@example.com"))
                .build();
    }
}