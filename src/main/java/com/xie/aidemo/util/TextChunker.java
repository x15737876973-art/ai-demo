package com.xie.aidemo.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本切分工具：固定长度 + 重叠的滑动窗口。
 *
 * <p>为什么要重叠：防止一句话被切断在两块之间，导致检索时语义丢失。</p>
 */
public class TextChunker {

    /**
     * 把长文本切成块。
     *
     * @param text      原始文本
     * @param chunkSize 每块长度
     * @param overlap   相邻块重叠长度
     * @return 切分后的块列表
     */
    public static List<String> split(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();

        // 参数保护：文本为空直接返回
        if (text == null || text.isEmpty()) {
            return chunks;
        }

        // 参数保护：块大小必须大于 0
        if (chunkSize <= 0) {
            return chunks;
        }

        // 参数保护：重叠不能大于等于块大小，否则会死循环
        if (overlap < 0) {
            overlap = 0;
        }
        if (overlap >= chunkSize) {
            overlap = chunkSize / 2;
        }

        int start = 0;
        int len = text.length();

        while (start < len) {
            // 结束位置不能超过文本长度
            int end = Math.min(start + chunkSize, len);

            // 切一刀
            chunks.add(text.substring(start, end));

            // 如果已经到结尾，退出，避免多加空块
            if (end == len) {
                break;
            }

            // 前进步长 = 块大小 - 重叠
            start = start + chunkSize - overlap;
        }

        return chunks;
    }

    /** 自测 */
    public static void main(String[] args) {
        String text = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        List<String> chunks = split(text, 10, 3);

        System.out.println("原文长度: " + text.length());
        System.out.println("切分成 " + chunks.size() + " 块:");
        for (int i = 0; i < chunks.size(); i++) {
            System.out.println("  块" + (i + 1) + ": [" + chunks.get(i) + "]");
        }
    }
}