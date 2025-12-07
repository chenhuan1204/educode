package com.workorder.dddcourse.judge.executor;

import com.workorder.dddcourse.judge.enums.ProgramLanguage;
import com.workorder.dddcourse.judge.model.ExecuteResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * 代码执行器
 */
@Slf4j
@Component
public class CodeExecutor {
    
    /**
     * 执行代码
     *
     * @param executablePath 可执行文件路径
     * @param language 编程语言
     * @param input 标准输入
     * @param timeLimit 时间限制(毫秒)
     * @param memoryLimit 内存限制(MB)
     * @param workDir 工作目录
     * @return 执行结果
     */
    public ExecuteResult execute(String executablePath, ProgramLanguage language,
                                 String input, int timeLimit, int memoryLimit, String workDir) {
        ExecuteResult result = new ExecuteResult();
        long startTime = System.currentTimeMillis();
        
        try {
            // 构建执行命令
            ProcessBuilder processBuilder = buildProcessBuilder(executablePath, language, workDir);
            
            // 启动进程
            Process process = processBuilder.start();
            
            // 写入标准输入
            if (input != null && !input.isEmpty()) {
                try (OutputStreamWriter writer = new OutputStreamWriter(
                        process.getOutputStream(), StandardCharsets.UTF_8)) {
                    writer.write(input);
                    writer.flush();
                }
            }
            
            // 读取标准输出
            StringBuilder output = new StringBuilder();
            Thread outputThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                    }
                } catch (IOException e) {
                    log.error("读取标准输出失败", e);
                }
            });
            outputThread.start();
            
            // 读取错误输出
            StringBuilder errorOutput = new StringBuilder();
            Thread errorThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        errorOutput.append(line).append("\n");
                    }
                } catch (IOException e) {
                    log.error("读取错误输出失败", e);
                }
            });
            errorThread.start();
            
            // 等待进程完成
            long timeLimitSeconds = timeLimit / 1000 + 1;
            boolean finished = process.waitFor(timeLimitSeconds, TimeUnit.SECONDS);
            
            // 等待输出读取完成
            outputThread.join(1000);
            errorThread.join(1000);
            
            long runtime = System.currentTimeMillis() - startTime;
            
            if (!finished) {
                // 超时
                process.destroyForcibly();
                result.setTimeout(true);
                result.setSuccess(false);
                result.setErrorOutput("程序执行超时");
            } else {
                result.setSuccess(process.exitValue() == 0);
                result.setExitCode(process.exitValue());
                result.setOutput(output.toString());
                result.setErrorOutput(errorOutput.toString());
                result.setTimeout(false);
            }
            
            result.setRuntime(runtime);
            // 注意: 实际内存使用需要通过操作系统API获取,这里简化处理
            result.setMemoryUsed(estimateMemoryUsage());
            result.setMemoryExceeded(result.getMemoryUsed() > memoryLimit * 1024L);
            
        } catch (Exception e) {
            log.error("代码执行失败", e);
            result.setSuccess(false);
            result.setErrorOutput("执行异常: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 构建进程构建器
     */
    private ProcessBuilder buildProcessBuilder(String executablePath, 
                                               ProgramLanguage language, String workDir) {
        ProcessBuilder processBuilder;
        
        switch (language) {
            case CPP:
                // C++直接执行编译后的文件
                processBuilder = new ProcessBuilder(executablePath);
                break;
                
            case JAVA:
                // Java执行class文件
                processBuilder = new ProcessBuilder("java", "-Xmx256m", executablePath);
                break;
                
            case PYTHON:
                // Python执行py文件
                processBuilder = new ProcessBuilder("python3", executablePath);
                break;
                
            case JAVASCRIPT:
                // Node.js执行js文件
                processBuilder = new ProcessBuilder("node", executablePath);
                break;
                
            default:
                throw new IllegalArgumentException("不支持的语言: " + language);
        }
        
        processBuilder.directory(new File(workDir));
        return processBuilder;
    }
    
    /**
     * 估算内存使用(简化实现)
     * 实际应该通过JNI或系统命令获取真实的内存使用
     */
    private long estimateMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / 1024; // 转换为KB
    }
}
