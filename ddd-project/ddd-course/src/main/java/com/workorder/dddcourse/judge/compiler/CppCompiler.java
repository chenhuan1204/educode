package com.workorder.dddcourse.judge.compiler;

import com.workorder.dddcourse.judge.enums.ProgramLanguage;
import com.workorder.dddcourse.judge.model.CompileResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

/**
 * C++编译器
 */
@Slf4j
@Component
public class CppCompiler implements CodeCompiler {
    
    private static final long COMPILE_TIMEOUT = 10; // 编译超时时间(秒)
    
    @Override
    public CompileResult compile(String code, ProgramLanguage language, String workDir) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 创建源文件
            String sourceFile = workDir + File.separator + "Main.cpp";
            String executableFile = workDir + File.separator + "Main";
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                executableFile += ".exe";
            }
            
            // 写入源代码
            Files.write(Paths.get(sourceFile), code.getBytes(StandardCharsets.UTF_8));
            
            // 构建编译命令
            ProcessBuilder processBuilder = new ProcessBuilder(
                "g++",
                sourceFile,
                "-o", executableFile,
                "-std=c++17",
                "-O2"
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
                return CompileResult.success(executableFile, compileTime);
            } else {
                return CompileResult.fail(output.toString());
            }
            
        } catch (Exception e) {
            log.error("C++编译失败", e);
            return CompileResult.fail("编译异常: " + e.getMessage());
        }
    }
    
    @Override
    public boolean supports(ProgramLanguage language) {
        return language == ProgramLanguage.CPP;
    }
}
