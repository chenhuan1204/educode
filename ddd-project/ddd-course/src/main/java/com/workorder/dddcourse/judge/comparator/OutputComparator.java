package com.workorder.dddcourse.judge.comparator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 输出比对器
 */
@Slf4j
@Component
public class OutputComparator {
    
    /**
     * 比较输出是否相同
     *
     * @param expected 期望输出
     * @param actual 实际输出
     * @return 是否相同
     */
    public boolean compare(String expected, String actual) {
        if (expected == null && actual == null) {
            return true;
        }
        if (expected == null || actual == null) {
            return false;
        }
        
        // 标准化输出(去除首尾空白,统一换行符)
        String normalizedExpected = normalizeOutput(expected);
        String normalizedActual = normalizeOutput(actual);
        
        return normalizedExpected.equals(normalizedActual);
    }
    
    /**
     * 标准化输出
     * 1. 去除每行首尾空白
     * 2. 统一换行符
     * 3. 去除末尾空行
     */
    private String normalizeOutput(String output) {
        if (output == null) {
            return "";
        }
        
        // 统一换行符
        output = output.replace("\r\n", "\n").replace("\r", "\n");
        
        // 分割成行
        String[] lines = output.split("\n");
        StringBuilder normalized = new StringBuilder();
        
        for (String line : lines) {
            // 去除每行首尾空白
            String trimmedLine = line.trim();
            if (!trimmedLine.isEmpty() || normalized.length() > 0) {
                if (normalized.length() > 0) {
                    normalized.append("\n");
                }
                normalized.append(trimmedLine);
            }
        }
        
        // 去除末尾空行
        String result = normalized.toString();
        while (result.endsWith("\n")) {
            result = result.substring(0, result.length() - 1);
        }
        
        return result;
    }
    
    /**
     * 获取差异详情(用于调试)
     */
    public String getDifference(String expected, String actual) {
        String normalizedExpected = normalizeOutput(expected);
        String normalizedActual = normalizeOutput(actual);
        
        StringBuilder diff = new StringBuilder();
        diff.append("期望输出:\n").append(normalizedExpected).append("\n\n");
        diff.append("实际输出:\n").append(normalizedActual).append("\n\n");
        
        if (normalizedExpected.length() != normalizedActual.length()) {
            diff.append("长度不同: 期望=").append(normalizedExpected.length())
                .append(", 实际=").append(normalizedActual.length());
        }
        
        return diff.toString();
    }
}
