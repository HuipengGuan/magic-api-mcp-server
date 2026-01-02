package com.example.magicapi.mcp.service;

import com.example.magicapi.mcp.model.Prompt;
import com.example.magicapi.mcp.model.PromptArgument;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 提示服务实现
 * 提供提示模板列表和获取功能
 */
@Slf4j
@Service
public class PromptService {

    private final Map<String, Prompt> prompts = new HashMap<>();

    public PromptService() {
        initializePrompts();
    }

    /**
     * 初始化提示列表
     */
    private void initializePrompts() {
//        // 示例提示 1: 问候
//        Prompt greetingPrompt = new Prompt();
//        greetingPrompt.setName("greeting");
//        greetingPrompt.setDescription("生成问候消息");
//
//        List<PromptArgument> greetingArgs = new ArrayList<>();
//
//        PromptArgument nameArg = new PromptArgument();
//        nameArg.setName("name");
//        nameArg.setDescription("要问候的人的名字");
//        nameArg.setRequired(true);
//        greetingArgs.add(nameArg);
//
//        PromptArgument langArg = new PromptArgument();
//        langArg.setName("language");
//        langArg.setDescription("问候语言: zh, en");
//        langArg.setRequired(false);
//        greetingArgs.add(langArg);
//
//        greetingPrompt.setArguments(greetingArgs);
//        prompts.put("greeting", greetingPrompt);
//
//        // 示例提示 2: 代码审查
//        Prompt codeReviewPrompt = new Prompt();
//        codeReviewPrompt.setName("code_review");
//        codeReviewPrompt.setDescription("生成代码审查提示");
//
//        List<PromptArgument> codeReviewArgs = new ArrayList<>();
//
//        PromptArgument codeArg = new PromptArgument();
//        codeArg.setName("code");
//        codeArg.setDescription("要审查的代码");
//        codeArg.setRequired(true);
//        codeReviewArgs.add(codeArg);
//
//        PromptArgument codeLangArg = new PromptArgument();
//        codeLangArg.setName("language");
//        codeLangArg.setDescription("编程语言");
//        codeLangArg.setRequired(false);
//        codeReviewArgs.add(codeLangArg);
//
//        codeReviewPrompt.setArguments(codeReviewArgs);
//        prompts.put("code_review", codeReviewPrompt);
//
//        // 示例提示 3: 文档生成
//        Prompt docPrompt = new Prompt();
//        docPrompt.setName("generate_doc");
//        docPrompt.setDescription("生成代码文档");
//
//        List<PromptArgument> docArgs = new ArrayList<>();
//
//        PromptArgument funcArg = new PromptArgument();
//        funcArg.setName("function");
//        funcArg.setDescription("函数名称");
//        funcArg.setRequired(true);
//        docArgs.add(funcArg);
//
//        PromptArgument descArg = new PromptArgument();
//        descArg.setName("description");
//        descArg.setDescription("函数描述");
//        descArg.setRequired(false);
//        docArgs.add(descArg);
//
//        docPrompt.setArguments(docArgs);
//        prompts.put("generate_doc", docPrompt);
    }

    /**
     * 列出所有可用提示
     */
    public List<Prompt> listPrompts() {
        return new ArrayList<>(prompts.values());
    }

    /**
     * 获取提示内容
     */
    public List<Map<String, Object>> getPrompt(String promptName, Map<String, Object> arguments) {
        log.info("获取提示: {}, 参数: {}", promptName, arguments);

        Prompt prompt = prompts.get(promptName);
        if (prompt == null) {
            Map<String, Object> errorContent = new HashMap<>();
            errorContent.put("type", "text");
            errorContent.put("text", "错误: 提示 '" + promptName + "' 不存在");

            Map<String, Object> errorMessage = new HashMap<>();
            errorMessage.put("role", "assistant");
            errorMessage.put("content", errorContent);

            return Arrays.asList(errorMessage);
        }

        String content = generatePromptContent(promptName, arguments);

        Map<String, Object> successContent = new HashMap<>();
        successContent.put("type", "text");
        successContent.put("text", content);

        Map<String, Object> successMessage = new HashMap<>();
        successMessage.put("role", "user");
        successMessage.put("content", successContent);

        return Arrays.asList(successMessage);
    }

    /**
     * 生成提示内容
     */
    private String generatePromptContent(String promptName, Map<String, Object> arguments) {
        switch (promptName) {
            case "greeting":
                return generateGreeting(arguments);
            case "code_review":
                return generateCodeReview(arguments);
            case "generate_doc":
                return generateDoc(arguments);
            default:
                return "提示内容未实现";
        }
    }

    /**
     * 生成问候提示
     */
    private String generateGreeting(Map<String, Object> arguments) {
        String name = (String) arguments.getOrDefault("name", "朋友");
        String language = (String) arguments.getOrDefault("language", "zh");

        if ("en".equals(language)) {
            return String.format("Hello, %s! Welcome to the MCP Server. How can I help you today?", name);
        } else {
            return String.format("你好，%s！欢迎使用 MCP 服务器。今天我能为你做些什么？", name);
        }
    }

    /**
     * 生成代码审查提示
     */
    private String generateCodeReview(Map<String, Object> arguments) {
        String code = (String) arguments.get("code");
        String language = (String) arguments.getOrDefault("language", "java");

        if (code == null) {
            return "错误: 代码参数是必需的";
        }

        return String.format(
                "请审查以下 %s 代码，并提供改进建议：\n\n" +
                "```%s\n" +
                "%s\n" +
                "```\n\n" +
                "请关注：\n" +
                "1. 代码质量和可读性\n" +
                "2. 潜在的 bug 和错误\n" +
                "3. 性能优化建议\n" +
                "4. 最佳实践\n",
                language, language, code);
    }

    /**
     * 生成文档提示
     */
    private String generateDoc(Map<String, Object> arguments) {
        String function = (String) arguments.get("function");
        String description = (String) arguments.getOrDefault("description", "");

        if (function == null) {
            return "错误: 函数名称是必需的";
        }

        return String.format(
                "请为以下函数生成文档：\n\n" +
                "函数名: %s\n" +
                "描述: %s\n\n" +
                "请生成包含以下内容的文档：\n" +
                "1. 函数说明\n" +
                "2. 参数说明\n" +
                "3. 返回值说明\n" +
                "4. 使用示例\n",
                function, description.isEmpty() ? "无" : description);
    }
}

