package com.xie.aidemo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@RestController
public class RagController {

    @Value("${ai.api.key}")
    private String apiKey;
    // ... 其他 @Value

    private List<String> books = new ArrayList<>();   // ← 必须有

    @jakarta.annotation.PostConstruct
    public void loadBooks() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get("C:\\java\\books.txt"), StandardCharsets.UTF_8);
        books = lines.subList(1, lines.size());
    }

    @GetMapping("/ask")
    public Object ask(@RequestParam String q) {
        return "知识库共 " + books.size() + " 本书";
    }
}






