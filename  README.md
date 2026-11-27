# ai-demo

AI 应用开发练习项目 · Spring Boot

## 技术栈

- Java 17
- Spring Boot 3.2.5
- 通义千问 API（OpenAI 兼容协议）

## 已实现功能

| 接口 | 方法 | 说明 |
|---|---|---|
| `/test` | GET | 调用大模型 API 测试 |
| `/api/upload` | POST | 上传 txt 文档到知识库 |
| `/express` | GET | 基于馆藏文件的关键词检索 |

## 快速启动

1. 在 `src/main/resources/application.properties` 配置千问 API：

\`\`\`properties
server.port=8081
ai.api.key=你的key
ai.api.url=https://maas.qianwenaiapi.com/compatible-mode/v1/chat/completions
ai.model=qwen-plus
\`\`\`

2. 运行 `AiDemoApplication`
3. 访问 http://localhost:8081/upload.html 上传文档

## 项目结构

\`\`\`
src/main/java/com/xie/aidemo/
├── AiDemoApplication.java
└── controller/
├── AiTestController.java      # 调用大模型测试
├── RagController.java         # 知识库检索
└── UploadController.java      # 文件上传
\`\`\`