package com.workorder.dddcourse.judge.compiler;

import com.workorder.dddcourse.judge.enums.ProgramLanguage;
import com.workorder.dddcourse.judge.model.CompileResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

/**
 * Java编译器
 */
@Slf4j
@Component
public class JavaCompiler implements CodeCompiler {
    
    private static final long COMPILE_TIMEOUT = 10;
    
    @Override
    public CompileResult compile(String code, ProgramLanguage language, String workDir) {
        long startTime = System.currentTimeMillis();
        
        try {
            // Java需要根据类名创建文件
            String className = extractClassName(code);
            String sourceFile = workDir + File.separator + className + ".java";
            
            // 写入源代码
            Files.write(Paths.get(sourceFile), code.getBytes(StandardCharsets.UTF_8));
            
            // 构建编译命令
            ProcessBuilder processBuilder = new ProcessBuilder(
                "javac",
                "-encoding", "UTF-8",
                sourceFile
            );
            processBuilder.directory(new File(workDir));
            processBuilder.redirectErrorStream(true);
            
            // 执行编译
            Process process = processBuilder.start();
            
            // 读取编译输出
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            // 等待编译完成
            boolean finished = process.waitFor(COMPILE_TIMEOUT, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return CompileResult.fail("编译超时");
            }
            
            long compileTime = System.currentTimeMillis() - startTime;
            
            // 检查编译结果
            if (process.exitValue() == 0) {
                // Java的可执行文件是类名
                return CompileResult.success(className, compileTime);
            } else {
                return CompileResult.fail(output.toString());
            }
            
        } catch (Exception e) {
            log.error("Java编译失败", e);
            return CompileResult.fail("编译异常: " + e.getMessage());
        }
    }
    
    @Override
    public boolean supports(ProgramLanguage language) {
        return language == ProgramLanguage.JAVA;
    }
    
    /**
     * 从代码中提取类名
     */
    private String extractClassName(String code) {
        // 简单的类名提取逻辑
        String[] lines = code.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("public class ")) {
                String className = line.substring("public class ".length());
                int index = className.indexOf(' ');
                if (index > 0) {
                    className = className.substring(0, index);
                }
                index = className.indexOf('{');
                if (index > 0) {
                    className = className.substring(0, index);
                }
                return className.trim();
            }
        }
        return "Main"; // 默认类名
    }
}
