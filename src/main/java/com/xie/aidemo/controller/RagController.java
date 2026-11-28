package com.xie.aidemo.controller;

import com.xie.aidemo.util.TextChunker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 知识库检索控制器。
 *
 * <p>启动时扫描 uploads 目录下的所有 txt 文档，切成块存入内存，
 * 后续检索时从这些块里查找相关内容。</p>
 */
@RestController
public class RagController {

    /** 上传目录 */
    private static final String UPLOAD_DIR = "C:\\java\\ai-demo\\uploads\\";

    /** 每块字符数 */
    private static final int CHUNK_SIZE = 500;

    /** 相邻块重叠字符数 */
    private static final int OVERLAP = 50;

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.model}")
    private String model;

    /** 所有文档切分后的块 */
    private List<String> chunks = new ArrayList<>();

    /**
     * 应用启动时加载知识库。
     * 扫描 uploads 目录下所有 .txt，逐个读取并切分。
     */
    @jakarta.annotation.PostConstruct
    public void loadBooks() {
        try {
            File dir = new File(UPLOAD_DIR);

            if (!dir.exists()) {
                System.out.println("上传目录不存在，知识库为空: " + UPLOAD_DIR);
                return;
            }

            File[] files = dir.listFiles();
            if (files == null || files.length == 0) {
                System.out.println("上传目录为空，知识库为空");
                return;
            }

            int fileCount = 0;

            for (File f : files) {
                if (!f.isFile() || !f.getName().endsWith(".txt")) {
                    continue;
                }

                String content = new String(
                        Files.readAllBytes(f.toPath()),
                        StandardCharsets.UTF_8
                );

                List<String> parts = TextChunker.split(content, CHUNK_SIZE, OVERLAP);

                chunks.addAll(parts);
                fileCount++;

                System.out.println("已加载: " + f.getName() + " -> " + parts.size() + " 块");
            }

            System.out.println("知识库加载完成: " + fileCount + " 个文档, 共 " + chunks.size() + " 个块");

            if (!chunks.isEmpty()) {
                String first = chunks.get(0);
                System.out.println("第一块内容: " + first.substring(0, Math.min(100, first.length())));
            }

        } catch (Exception e) {
            System.out.println("知识库加载失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 检索：从知识库中找出与问题相关的块（返回原始数据）。
     */
    @GetMapping("/ask")
    public Object ask(@RequestParam String q) {

        String cleaned = clean(q);
        if (cleaned.isEmpty()) {
            return "请提出具体问题";
        }

        List<String> hits = retrieve(cleaned);

        if (hits.isEmpty()) {
            return "知识库中没有找到与「" + cleaned + "」相关的内容";
        }
        return hits;
    }

    /**
     * RAG 问答：检索 + 拼 Prompt + 调用大模型生成。
     */
    @GetMapping("/chat")
    public Object chat(@RequestParam String q) {

        String cleaned = clean(q);
        List<String> hits = cleaned.isEmpty() ? new ArrayList<>() : retrieve(cleaned);

        // 拼 Prompt
        String prompt;
        if (hits.isEmpty()) {
            prompt = "本馆暂未收录与「" + q + "」相关的图书。";
        } else {
            StringBuilder context = new StringBuilder();
            for (String h : hits) {
                context.append(h).append("\n\n");
            }
            prompt = "【馆藏资料】\n" + context
                    + "\n【用户问题】\n" + q
                    + "\n\n请严格依据上述馆藏资料回答问题。"
                    + "资料中没有的信息不要编造，如实说未收录。";
        }

        // 调用千问
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "你是一个图书管理员助手，只能依据提供的馆藏资料回答，严禁编造。"),
                        Map.of("role", "user", "content", prompt)
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        Map<?, ?> result = rt.postForObject(apiUrl, request, Map.class);

        // 取出回答
        List<?> choices = (List<?>) result.get("choices");
        Map<?, ?> first = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) first.get("message");

        return message.get("content");
    }

    /**
     * 查看知识库所有块（调试用）。
     */
    @GetMapping("/chunks")
    public Object showChunks() {
        return chunks;
    }

    /**
     * 清洗问题：去掉常见问句用词。
     */
    private String clean(String q) {
        return q.replace("有", "")
                .replace("吗", "")
                .replace("？", "")
                .replace("?", "")
                .replace("的", "")
                .replace("请问", "")
                .trim();
    }

    /**
     * 关键词检索：返回最多 3 个包含关键词的块。
     */
    private List<String> retrieve(String cleaned) {
        List<String> hits = new ArrayList<>();
        for (String chunk : chunks) {
            if (chunk.contains(cleaned)) {
                hits.add(chunk);
            }
        }
        if (hits.size() > 3) {
            hits = hits.subList(0, 3);
        }
        return hits;
    }
}