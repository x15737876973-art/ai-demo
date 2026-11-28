# ai-demo

AI 应用开发练习项目 · Spring Boot + 通义千问

## 技术栈

- Java 17
- Spring Boot 3.2.5
- 通义千问 API（OpenAI 兼容协议）
- Maven

## 已实现功能

| 接口 | 方法 | 说明 |
|---|---|---|
| `/test` | GET | 调用大模型 API，验证接口连通 |
| `/api/upload` | POST | 上传 txt 文档到知识库 |
| `/ask` | GET | 基于馆藏文件的关键词检索 |

## 快速启动

1. 在 `src/main/resources/application.properties` 中配置千问 API：

```properties
server.port=8081
ai.api.key=你的千问API Key
ai.api.url=https://maas.qianwenaiapi.com/compatible-mode/v1/chat/completions
ai.model=qwen-plus
```

2. 启动 `AiDemoApplication`

3. 访问 http://localhost:8081/upload.html 上传文档

## 项目结构

```
src/main/java/com/xie/aidemo/
├── AiDemoApplication.java          启动类
└── controller/
    ├── AiTestController.java       调用大模型 API 测试
    ├── RagController.java          知识库检索
    └── UploadController.java       文件上传
```
## 项目简介

基于 RAG（检索增强生成）的知识库问答系统。

## 核心流程

1. **文档上传**：接收 txt 文档，做非空、格式、大小三层校验
2. **文本切分**：滑动窗口算法，块大小 500 字符，重叠 50 字符，防止语义被切断
3. **关键词检索**：清洗问题后匹配相关文本块，最多取前 3 块
4. **Prompt 增强**：将检索结果注入上下文，配合 System Prompt 硬约束防幻觉
5. **大模型生成**：调用通义千问 API 生成自然语言回答

## 技术亮点

- 文本切分处理了 `overlap >= chunkSize` 导致的死循环边界
- Prompt 设计采用「资料 + 问题 + 约束」结构，明确要求模型不得编造
- 检索为空时返回固定话术，不给模型编造机会
- 文件上传使用流式读写，避免 `transferTo` 的临时目录依赖
## 学习笔记


### 调用大模型需要什么

1. **API 地址**：OpenAI 兼容的 `/chat/completions` 端点
2. **认证头**：`Authorization: Bearer <API_KEY>`
3. **请求体**：`{"model": "...", "messages": [{"role": "user", "content": "..."}]}`

### 为什么用 HttpEntity

`RestTemplate.postForObject(url, body, Class)` 这个重载只能发请求体，带不了请求头。
而调用大模型必须携带 `Authorization` 头，所以要用 `HttpEntity` 把 header 和 body 一起封装。

### 遇到的问题与解决

| 问题 | 原因 | 解决 |
|---|---|---|
| Maven 找不到父 POM | 使用了 Maven Wrapper，镜像无该版本 | 改用本地已安装的 Maven |
| `401 Unauthorized` | 没带 `Authorization` 请求头 | 使用 `HttpHeaders.setBearerAuth()` |
| `UnknownHostException` | 域名拼写错误 | 核对正确的 API 域名 |
| `MalformedInputException` | 文件编码是 UTF-16，代码按 UTF-8 读 | 用 `Out-File -Encoding utf8` 重新生成 |