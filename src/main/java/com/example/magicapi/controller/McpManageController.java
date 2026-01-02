package com.example.magicapi.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.ssssssss.magicapi.core.service.MagicAPIService;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP 管理页面控制器
 * 提供 MCP 项目管理界面
 */
@Slf4j
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class McpManageController {

    private final MagicAPIService magicAPIService;

    @Value("${server.port:9999}")
    private int serverPort;

    /**
     * MCP 管理页面
     */
    @GetMapping(value = "/manage", produces = MediaType.TEXT_HTML_VALUE)
    public String managePage() {
        String baseUrl = "http://localhost:" + serverPort;
        
        return "<!DOCTYPE html>\n" +
                "<html lang=\"zh-CN\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>MCP 项目管理</title>\n" +
                "    <style>\n" +
                "        :root {\n" +
                "            --bg-primary: #0d1117;\n" +
                "            --bg-secondary: #161b22;\n" +
                "            --bg-tertiary: #21262d;\n" +
                "            --border-color: #30363d;\n" +
                "            --text-primary: #e6edf3;\n" +
                "            --text-secondary: #8b949e;\n" +
                "            --accent-green: #3fb950;\n" +
                "            --accent-blue: #58a6ff;\n" +
                "            --accent-purple: #a371f7;\n" +
                "            --accent-orange: #d29922;\n" +
                "            --accent-red: #f85149;\n" +
                "        }\n" +
                "        * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "        body {\n" +
                "            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Noto Sans', Helvetica, Arial, sans-serif;\n" +
                "            background: var(--bg-primary);\n" +
                "            color: var(--text-primary);\n" +
                "            line-height: 1.6;\n" +
                "            min-height: 100vh;\n" +
                "        }\n" +
                "        .container {\n" +
                "            max-width: 1200px;\n" +
                "            margin: 0 auto;\n" +
                "            padding: 24px;\n" +
                "        }\n" +
                "        header {\n" +
                "            background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-tertiary) 100%);\n" +
                "            border-bottom: 1px solid var(--border-color);\n" +
                "            padding: 32px 0;\n" +
                "            margin-bottom: 32px;\n" +
                "        }\n" +
                "        header .container {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 16px;\n" +
                "        }\n" +
                "        .logo {\n" +
                "            font-size: 48px;\n" +
                "        }\n" +
                "        h1 {\n" +
                "            font-size: 28px;\n" +
                "            font-weight: 600;\n" +
                "            background: linear-gradient(90deg, var(--accent-blue), var(--accent-purple));\n" +
                "            -webkit-background-clip: text;\n" +
                "            -webkit-text-fill-color: transparent;\n" +
                "        }\n" +
                "        .subtitle {\n" +
                "            color: var(--text-secondary);\n" +
                "            font-size: 14px;\n" +
                "            margin-top: 4px;\n" +
                "        }\n" +
                "        .grid {\n" +
                "            display: grid;\n" +
                "            grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));\n" +
                "            gap: 24px;\n" +
                "            margin-bottom: 32px;\n" +
                "        }\n" +
                "        .card {\n" +
                "            background: var(--bg-secondary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "            border-radius: 12px;\n" +
                "            padding: 24px;\n" +
                "            transition: border-color 0.2s, box-shadow 0.2s;\n" +
                "        }\n" +
                "        .card:hover {\n" +
                "            border-color: var(--accent-blue);\n" +
                "            box-shadow: 0 0 20px rgba(88, 166, 255, 0.1);\n" +
                "        }\n" +
                "        .card-header {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 12px;\n" +
                "            margin-bottom: 16px;\n" +
                "            padding-bottom: 16px;\n" +
                "            border-bottom: 1px solid var(--border-color);\n" +
                "        }\n" +
                "        .card-icon {\n" +
                "            font-size: 24px;\n" +
                "        }\n" +
                "        .card-title {\n" +
                "            font-size: 18px;\n" +
                "            font-weight: 600;\n" +
                "        }\n" +
                "        .status-badge {\n" +
                "            display: inline-flex;\n" +
                "            align-items: center;\n" +
                "            gap: 6px;\n" +
                "            padding: 4px 12px;\n" +
                "            border-radius: 16px;\n" +
                "            font-size: 12px;\n" +
                "            font-weight: 500;\n" +
                "        }\n" +
                "        .status-active {\n" +
                "            background: rgba(63, 185, 80, 0.15);\n" +
                "            color: var(--accent-green);\n" +
                "        }\n" +
                "        .status-inactive {\n" +
                "            background: rgba(139, 148, 158, 0.15);\n" +
                "            color: var(--text-secondary);\n" +
                "        }\n" +
                "        pre {\n" +
                "            background: var(--bg-primary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "            border-radius: 8px;\n" +
                "            padding: 16px;\n" +
                "            overflow-x: auto;\n" +
                "            font-family: 'SF Mono', 'Fira Code', Consolas, monospace;\n" +
                "            font-size: 13px;\n" +
                "            line-height: 1.5;\n" +
                "        }\n" +
                "        code {\n" +
                "            font-family: 'SF Mono', 'Fira Code', Consolas, monospace;\n" +
                "            background: var(--bg-tertiary);\n" +
                "            padding: 2px 6px;\n" +
                "            border-radius: 4px;\n" +
                "            font-size: 13px;\n" +
                "        }\n" +
                "        .btn {\n" +
                "            display: inline-flex;\n" +
                "            align-items: center;\n" +
                "            gap: 8px;\n" +
                "            padding: 10px 20px;\n" +
                "            border: none;\n" +
                "            border-radius: 8px;\n" +
                "            font-size: 14px;\n" +
                "            font-weight: 500;\n" +
                "            cursor: pointer;\n" +
                "            transition: all 0.2s;\n" +
                "            text-decoration: none;\n" +
                "        }\n" +
                "        .btn-primary {\n" +
                "            background: var(--accent-green);\n" +
                "            color: #fff;\n" +
                "        }\n" +
                "        .btn-primary:hover {\n" +
                "            background: #2ea043;\n" +
                "        }\n" +
                "        .btn-secondary {\n" +
                "            background: var(--bg-tertiary);\n" +
                "            color: var(--text-primary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "        }\n" +
                "        .btn-secondary:hover {\n" +
                "            background: var(--border-color);\n" +
                "        }\n" +
                "        .btn-sm {\n" +
                "            padding: 6px 12px;\n" +
                "            font-size: 12px;\n" +
                "        }\n" +
                "        .project-list {\n" +
                "            display: flex;\n" +
                "            flex-direction: column;\n" +
                "            gap: 12px;\n" +
                "        }\n" +
                "        .project-item {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: space-between;\n" +
                "            padding: 16px;\n" +
                "            background: var(--bg-primary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "            border-radius: 8px;\n" +
                "            transition: border-color 0.2s;\n" +
                "        }\n" +
                "        .project-item:hover {\n" +
                "            border-color: var(--accent-blue);\n" +
                "        }\n" +
                "        .project-item.active {\n" +
                "            border-color: var(--accent-green);\n" +
                "            background: rgba(63, 185, 80, 0.05);\n" +
                "        }\n" +
                "        .project-info h4 {\n" +
                "            font-size: 15px;\n" +
                "            margin-bottom: 4px;\n" +
                "        }\n" +
                "        .project-info p {\n" +
                "            font-size: 13px;\n" +
                "            color: var(--text-secondary);\n" +
                "        }\n" +
                "        .project-path {\n" +
                "            color: var(--accent-blue);\n" +
                "            font-family: 'SF Mono', monospace;\n" +
                "        }\n" +
                "        .doc-links {\n" +
                "            display: flex;\n" +
                "            flex-direction: column;\n" +
                "            gap: 8px;\n" +
                "        }\n" +
                "        .doc-link {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 12px;\n" +
                "            padding: 12px 16px;\n" +
                "            background: var(--bg-primary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "            border-radius: 8px;\n" +
                "            color: var(--text-primary);\n" +
                "            text-decoration: none;\n" +
                "            transition: all 0.2s;\n" +
                "        }\n" +
                "        .doc-link:hover {\n" +
                "            border-color: var(--accent-purple);\n" +
                "            background: var(--bg-tertiary);\n" +
                "        }\n" +
                "        .doc-link .icon { font-size: 20px; }\n" +
                "        .doc-link .title { font-weight: 500; }\n" +
                "        .doc-link .desc { font-size: 12px; color: var(--text-secondary); }\n" +
                "        .endpoint-list {\n" +
                "            display: flex;\n" +
                "            flex-direction: column;\n" +
                "            gap: 8px;\n" +
                "        }\n" +
                "        .endpoint {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 12px;\n" +
                "            padding: 10px 14px;\n" +
                "            background: var(--bg-primary);\n" +
                "            border-radius: 6px;\n" +
                "        }\n" +
                "        .method {\n" +
                "            padding: 4px 8px;\n" +
                "            border-radius: 4px;\n" +
                "            font-size: 11px;\n" +
                "            font-weight: 600;\n" +
                "            font-family: monospace;\n" +
                "        }\n" +
                "        .method-get { background: rgba(88, 166, 255, 0.2); color: var(--accent-blue); }\n" +
                "        .method-post { background: rgba(63, 185, 80, 0.2); color: var(--accent-green); }\n" +
                "        .endpoint-path {\n" +
                "            font-family: 'SF Mono', monospace;\n" +
                "            font-size: 13px;\n" +
                "            color: var(--text-secondary);\n" +
                "        }\n" +
                "        .toast {\n" +
                "            position: fixed;\n" +
                "            bottom: 24px;\n" +
                "            right: 24px;\n" +
                "            padding: 16px 24px;\n" +
                "            background: var(--bg-tertiary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "            border-radius: 8px;\n" +
                "            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);\n" +
                "            display: none;\n" +
                "            animation: slideIn 0.3s ease;\n" +
                "        }\n" +
                "        .toast.success { border-color: var(--accent-green); }\n" +
                "        .toast.error { border-color: var(--accent-red); }\n" +
                "        @keyframes slideIn {\n" +
                "            from { transform: translateX(100%); opacity: 0; }\n" +
                "            to { transform: translateX(0); opacity: 1; }\n" +
                "        }\n" +
                "        .loading {\n" +
                "            display: inline-block;\n" +
                "            width: 16px;\n" +
                "            height: 16px;\n" +
                "            border: 2px solid var(--border-color);\n" +
                "            border-top-color: var(--accent-blue);\n" +
                "            border-radius: 50%;\n" +
                "            animation: spin 0.8s linear infinite;\n" +
                "        }\n" +
                "        @keyframes spin {\n" +
                "            to { transform: rotate(360deg); }\n" +
                "        }\n" +
                "        .empty-state {\n" +
                "            text-align: center;\n" +
                "            padding: 32px;\n" +
                "            color: var(--text-secondary);\n" +
                "        }\n" +
                "        .empty-state .icon { font-size: 48px; margin-bottom: 16px; }\n" +
                "        .copy-btn {\n" +
                "            position: absolute;\n" +
                "            top: 8px;\n" +
                "            right: 8px;\n" +
                "            padding: 6px 10px;\n" +
                "            background: var(--bg-tertiary);\n" +
                "            border: 1px solid var(--border-color);\n" +
                "            border-radius: 6px;\n" +
                "            color: var(--text-secondary);\n" +
                "            cursor: pointer;\n" +
                "            font-size: 12px;\n" +
                "        }\n" +
                "        .copy-btn:hover { background: var(--border-color); color: var(--text-primary); }\n" +
                "        .code-block { position: relative; }\n" +
                "        footer {\n" +
                "            margin-top: 48px;\n" +
                "            padding: 24px 0;\n" +
                "            border-top: 1px solid var(--border-color);\n" +
                "            text-align: center;\n" +
                "            color: var(--text-secondary);\n" +
                "            font-size: 13px;\n" +
                "        }\n" +
                "        footer a { color: var(--accent-blue); text-decoration: none; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <header>\n" +
                "        <div class=\"container\">\n" +
                "            <span class=\"logo\">🔮</span>\n" +
                "            <div>\n" +
                "                <h1>MCP 项目管理</h1>\n" +
                "                <p class=\"subtitle\">Magic API + Model Context Protocol</p>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </header>\n" +
                "\n" +
                "    <div class=\"container\">\n" +
                "        <div class=\"grid\">\n" +
                "            <!-- Cursor 配置 -->\n" +
                "            <div class=\"card\">\n" +
                "                <div class=\"card-header\">\n" +
                "                    <span class=\"card-icon\">⚙️</span>\n" +
                "                    <span class=\"card-title\">Cursor 配置</span>\n" +
                "                </div>\n" +
                "                <p style=\"margin-bottom: 16px; color: var(--text-secondary);\">\n" +
                "                    在 Cursor 设置中添加以下 MCP 配置：\n" +
                "                </p>\n" +
                "                <div class=\"code-block\">\n" +
                "                    <button class=\"copy-btn\" onclick=\"copyConfig()\">📋 复制</button>\n" +
                "                    <pre id=\"cursorConfig\">{\n" +
                "  \"mcpServers\": {\n" +
                "    \"magic-api-mcp\": {\n" +
                "      \"url\": \"" + baseUrl + "/mcp/sse\",\n" +
                "      \"type\": \"sse\"\n" +
                "    }\n" +
                "  }\n" +
                "}</pre>\n" +
                "                </div>\n" +
                "                <p style=\"margin-top: 12px; font-size: 13px; color: var(--text-secondary);\">\n" +
                "                    📁 配置文件路径：<code>~/.cursor/mcp.json</code>\n" +
                "                </p>\n" +
                "            </div>\n" +
                "\n" +
                "            <!-- MCP 端点 -->\n" +
                "            <div class=\"card\">\n" +
                "                <div class=\"card-header\">\n" +
                "                    <span class=\"card-icon\">🔗</span>\n" +
                "                    <span class=\"card-title\">MCP 端点</span>\n" +
                "                </div>\n" +
                "                <div class=\"endpoint-list\">\n" +
                "                    <div class=\"endpoint\">\n" +
                "                        <span class=\"method method-get\">GET</span>\n" +
                "                        <span class=\"endpoint-path\">" + baseUrl + "/mcp/sse</span>\n" +
                "                    </div>\n" +
                "                    <div class=\"endpoint\">\n" +
                "                        <span class=\"method method-post\">POST</span>\n" +
                "                        <span class=\"endpoint-path\">" + baseUrl + "/mcp/message</span>\n" +
                "                    </div>\n" +
                "                    <div class=\"endpoint\">\n" +
                "                        <span class=\"method method-get\">GET</span>\n" +
                "                        <span class=\"endpoint-path\">" + baseUrl + "/mcp/health</span>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "\n" +
                "        <!-- 项目列表 -->\n" +
                "        <div class=\"card\" style=\"margin-bottom: 24px;\">\n" +
                "            <div class=\"card-header\">\n" +
                "                <span class=\"card-icon\">📦</span>\n" +
                "                <span class=\"card-title\">MCP 项目列表</span>\n" +
                "                <button class=\"btn btn-secondary btn-sm\" onclick=\"loadProjects()\" style=\"margin-left: auto;\">🔄 刷新</button>\n" +
                "            </div>\n" +
                "            <div id=\"projectList\" class=\"project-list\">\n" +
                "                <div class=\"empty-state\">\n" +
                "                    <div class=\"loading\"></div>\n" +
                "                    <p style=\"margin-top: 12px;\">加载中...</p>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "\n" +
                "        <div class=\"grid\">\n" +
                "            <!-- 文档链接 -->\n" +
                "            <div class=\"card\">\n" +
                "                <div class=\"card-header\">\n" +
                "                    <span class=\"card-icon\">📚</span>\n" +
                "                    <span class=\"card-title\">文档资源</span>\n" +
                "                </div>\n" +
                "                <div class=\"doc-links\">\n" +
                "                    <a href=\"" + baseUrl + "/api/web/index.html\" target=\"_blank\" class=\"doc-link\">\n" +
                "                        <span class=\"icon\">🎯</span>\n" +
                "                        <div>\n" +
                "                            <div class=\"title\">Magic API 管理界面</div>\n" +
                "                            <div class=\"desc\">可视化接口管理和调试</div>\n" +
                "                        </div>\n" +
                "                    </a>\n" +
                "                    <a href=\"" + baseUrl + "/swagger-ui/index.html\" target=\"_blank\" class=\"doc-link\">\n" +
                "                        <span class=\"icon\">📋</span>\n" +
                "                        <div>\n" +
                "                            <div class=\"title\">Swagger API 文档</div>\n" +
                "                            <div class=\"desc\">在线接口测试和文档</div>\n" +
                "                        </div>\n" +
                "                    </a>\n" +
                "                    <a href=\"https://www.ssssssss.org/magic-api\" target=\"_blank\" class=\"doc-link\">\n" +
                "                        <span class=\"icon\">📖</span>\n" +
                "                        <div>\n" +
                "                            <div class=\"title\">Magic API 官方文档</div>\n" +
                "                            <div class=\"desc\">框架完整使用指南</div>\n" +
                "                        </div>\n" +
                "                    </a>\n" +
                "                    <a href=\"https://modelcontextprotocol.io\" target=\"_blank\" class=\"doc-link\">\n" +
                "                        <span class=\"icon\">🌐</span>\n" +
                "                        <div>\n" +
                "                            <div class=\"title\">MCP 协议规范</div>\n" +
                "                            <div class=\"desc\">Model Context Protocol 官方文档</div>\n" +
                "                        </div>\n" +
                "                    </a>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <!-- MCP 工具列表 -->\n" +
                "            <div class=\"card\">\n" +
                "                <div class=\"card-header\">\n" +
                "                    <span class=\"card-icon\">🛠️</span>\n" +
                "                    <span class=\"card-title\">可用工具</span>\n" +
                "                </div>\n" +
                "                <div style=\"display: grid; grid-template-columns: 1fr 1fr; gap: 8px;\">\n" +
                "                    <div class=\"endpoint\"><code>currentMcpProject</code></div>\n" +
                "                    <div class=\"endpoint\"><code>mcpProjectList</code></div>\n" +
                "                    <div class=\"endpoint\"><code>activeMcpProject</code></div>\n" +
                "                    <div class=\"endpoint\"><code>initMcpProject</code></div>\n" +
                "                    <div class=\"endpoint\"><code>showTables</code></div>\n" +
                "                    <div class=\"endpoint\"><code>showTableStructure</code></div>\n" +
                "                    <div class=\"endpoint\"><code>showTableData</code></div>\n" +
                "                    <div class=\"endpoint\"><code>querySql</code></div>\n" +
                "                    <div class=\"endpoint\"><code>excuteSql</code></div>\n" +
                "                    <div class=\"endpoint\"><code>showApis</code></div>\n" +
                "                    <div class=\"endpoint\"><code>showApiByPath</code></div>\n" +
                "                    <div class=\"endpoint\"><code>createApi</code></div>\n" +
                "                    <div class=\"endpoint\"><code>testApi</code></div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "\n" +
                "        <footer>\n" +
                "            <p>Magic API MCP Server v1.1.0 · <a href=\"https://github.com\" target=\"_blank\">GitHub</a></p>\n" +
                "        </footer>\n" +
                "    </div>\n" +
                "\n" +
                "    <div id=\"toast\" class=\"toast\"></div>\n" +
                "\n" +
                "    <script>\n" +
                "        const API_BASE = '" + baseUrl + "';\n" +
                "\n" +
                "        // 页面加载时获取项目列表\n" +
                "        document.addEventListener('DOMContentLoaded', loadProjects);\n" +
                "\n" +
                "        async function loadProjects() {\n" +
                "            const container = document.getElementById('projectList');\n" +
                "            container.innerHTML = '<div class=\"empty-state\"><div class=\"loading\"></div><p style=\"margin-top: 12px;\">加载中...</p></div>';\n" +
                "\n" +
                "            try {\n" +
                "                // 获取当前激活的项目\n" +
                "                const currentRes = await fetch(API_BASE + '/mcpServers/currentMcpProject');\n" +
                "                const currentData = await currentRes.json();\n" +
                "                const currentProjectId = currentData.code === 200 ? currentData.data?.projectId : null;\n" +
                "\n" +
                "                // 获取项目列表\n" +
                "                const listRes = await fetch(API_BASE + '/mcpServers/mcpProjectList');\n" +
                "                const listData = await listRes.json();\n" +
                "\n" +
                "                if (listData.code === 200 && listData.data && listData.data.length > 0) {\n" +
                "                    container.innerHTML = listData.data.map(project => `\n" +
                "                        <div class=\"project-item ${project.projectId === currentProjectId ? 'active' : ''}\">\n" +
                "                            <div class=\"project-info\">\n" +
                "                                <h4>\n" +
                "                                    ${project.projectName}\n" +
                "                                    ${project.projectId === currentProjectId ? '<span class=\"status-badge status-active\">● 已激活</span>' : ''}\n" +
                "                                </h4>\n" +
                "                                <p>\n" +
                "                                    <span class=\"project-path\">${project.projectRootPath}</span>\n" +
                "                                    · ${project.projectDescribe || '无描述'}\n" +
                "                                </p>\n" +
                "                            </div>\n" +
                "                            ${project.projectId !== currentProjectId ? \n" +
                "                                `<button class=\"btn btn-primary btn-sm\" onclick=\"activateProject(${project.projectId})\">激活</button>` : \n" +
                "                                '<span class=\"status-badge status-active\">当前项目</span>'\n" +
                "                            }\n" +
                "                        </div>\n" +
                "                    `).join('');\n" +
                "                } else {\n" +
                "                    container.innerHTML = `\n" +
                "                        <div class=\"empty-state\">\n" +
                "                            <div class=\"icon\">📭</div>\n" +
                "                            <p>暂无 MCP 项目</p>\n" +
                "                            <p style=\"font-size: 13px; margin-top: 8px;\">使用 Cursor 调用 <code>initMcpProject</code> 工具创建项目</p>\n" +
                "                        </div>\n" +
                "                    `;\n" +
                "                }\n" +
                "            } catch (error) {\n" +
                "                console.error('加载项目列表失败:', error);\n" +
                "                container.innerHTML = `\n" +
                "                    <div class=\"empty-state\">\n" +
                "                        <div class=\"icon\">❌</div>\n" +
                "                        <p>加载失败</p>\n" +
                "                        <p style=\"font-size: 13px; margin-top: 8px;\">${error.message}</p>\n" +
                "                    </div>\n" +
                "                `;\n" +
                "            }\n" +
                "        }\n" +
                "\n" +
                "        async function activateProject(projectId) {\n" +
                "            try {\n" +
                "                const res = await fetch(API_BASE + '/mcpServers/activeMcpProject?projectId=' + projectId);\n" +
                "                const data = await res.json();\n" +
                "\n" +
                "                if (data.code === 200) {\n" +
                "                    showToast('项目激活成功！', 'success');\n" +
                "                    loadProjects();\n" +
                "                } else {\n" +
                "                    showToast(data.message || '激活失败', 'error');\n" +
                "                }\n" +
                "            } catch (error) {\n" +
                "                showToast('激活失败: ' + error.message, 'error');\n" +
                "            }\n" +
                "        }\n" +
                "\n" +
                "        function copyConfig() {\n" +
                "            const config = document.getElementById('cursorConfig').textContent;\n" +
                "            navigator.clipboard.writeText(config).then(() => {\n" +
                "                showToast('配置已复制到剪贴板！', 'success');\n" +
                "            }).catch(() => {\n" +
                "                showToast('复制失败，请手动复制', 'error');\n" +
                "            });\n" +
                "        }\n" +
                "\n" +
                "        function showToast(message, type = 'success') {\n" +
                "            const toast = document.getElementById('toast');\n" +
                "            toast.textContent = message;\n" +
                "            toast.className = 'toast ' + type;\n" +
                "            toast.style.display = 'block';\n" +
                "            setTimeout(() => { toast.style.display = 'none'; }, 3000);\n" +
                "        }\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
    }

    /**
     * 获取当前 MCP 项目信息 API
     */
    @GetMapping("/manage/api/current")
    public Object getCurrentProject() {
        try {
            return magicAPIService.call("get", "/mcpServers/currentMcpProject", new HashMap<>());
        } catch (Exception e) {
            log.error("获取当前项目失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("code", -1);
            error.put("message", e.getMessage());
            return error;
        }
    }

    /**
     * 获取 MCP 项目列表 API
     */
    @GetMapping("/manage/api/list")
    public Object getProjectList() {
        try {
            return magicAPIService.call("get", "/mcpServers/mcpProjectList", new HashMap<>());
        } catch (Exception e) {
            log.error("获取项目列表失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("code", -1);
            error.put("message", e.getMessage());
            return error;
        }
    }

    /**
     * 激活 MCP 项目 API
     */
    @GetMapping("/manage/api/activate")
    public Object activateProject(@RequestParam("projectId") Integer projectId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("projectId", projectId);
            return magicAPIService.call("get", "/mcpServers/activeMcpProject", params);
        } catch (Exception e) {
            log.error("激活项目失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("code", -1);
            error.put("message", e.getMessage());
            return error;
        }
    }
}

