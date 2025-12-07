package com.workorder.dddcourse.judge;

import com.workorder.dddcourse.judge.comparator.OutputComparator;
import com.workorder.dddcourse.judge.compiler.CodeCompiler;
import com.workorder.dddcourse.judge.enums.JudgeStatus;
import com.workorder.dddcourse.judge.enums.ProgramLanguage;
import com.workorder.dddcourse.judge.executor.CodeExecutor;
import com.workorder.dddcourse.judge.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 判题引擎
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JudgeEngine {
    
    private final List<CodeCompiler> compilers;
    private final CodeExecutor executor;
    private final OutputComparator comparator;
    
    // 判题工作目录
    private static final String JUDGE_WORK_DIR = System.getProperty("java.io.tmpdir") + File.separator + "judge";
    
    /**
     * 执行判题
     *
     * @param context 判题上下文
     * @return 判题结果
     */
    public JudgeResult judge(JudgeContext context) {
        String workDir = null;
        
        try {
            // 创建临时工作目录
            workDir = createWorkDir(context.getSubmissionId());
            
            // 获取编程语言
            ProgramLanguage language = ProgramLanguage.fromName(context.getLanguage());
            
            // 1. 编译代码
            CompileResult compileResult = compile(context.getCode(), language, workDir);
            if (!compileResult.isSuccess()) {
                return JudgeResult.fail(JudgeStatus.COMPILE_ERROR, compileResult.getErrorMessage());
            }
            
            // 2. 执行代码
            ExecuteResult executeResult = executor.execute(
                compileResult.getExecutablePath(),
                language,
                context.getInput(),
                context.getTimeLimit(),
                context.getMemoryLimit(),
                workDir
            );
            
            // 3. 检查执行结果
            if (executeResult.isTimeout()) {
                return JudgeResult.fail(JudgeStatus.TIME_LIMIT_EXCEEDED, "程序执行超时");
            }
            
            if (executeResult.isMemoryExceeded()) {
                return JudgeResult.fail(JudgeStatus.MEMORY_LIMIT_EXCEEDED, "内存超限");
            }
            
            if (!executeResult.isSuccess()) {
                String errorMsg = executeResult.getErrorOutput();
                if (errorMsg == null || errorMsg.isEmpty()) {
                    errorMsg = "运行时错误 (退出码: " + executeResult.getExitCode() + ")";
                }
                return JudgeResult.fail(JudgeStatus.RUNTIME_ERROR, errorMsg);
            }
            
            // 4. 比较输出
            String actualOutput = executeResult.getOutput();
            String expectedOutput = context.getExpectedOutput();
            
            boolean outputMatches = comparator.compare(expectedOutput, actualOutput);
            
            if (outputMatches) {
                return JudgeResult.success(
                    actualOutput,
                    executeResult.getRuntime(),
                    executeResult.getMemoryUsed()
                );
            } else {
                JudgeResult result = JudgeResult.fail(
                    JudgeStatus.WRONG_ANSWER,
                    "输出不匹配\n" + comparator.getDifference(expectedOutput, actualOutput)
                );
                result.setOutput(actualOutput);
                result.setRuntime(executeResult.getRuntime());
                result.setMemoryUsed(executeResult.getMemoryUsed());
                return result;
            }
            
        } catch (Exception e) {
            log.error("判题异常", e);
            return JudgeResult.fail(JudgeStatus.SYSTEM_ERROR, "系统错误: " + e.getMessage());
        } finally {
            // 清理工作目录
            if (workDir != null) {
                cleanupWorkDir(workDir);
            }
        }
    }
    
    /**
     * 编译代码
     */
    private CompileResult compile(String code, ProgramLanguage language, String workDir) {
        // 查找支持该语言的编译器
        CodeCompiler compiler = compilers.stream()
            .filter(c -> c.supports(language))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("不支持的编程语言: " + language));
        
        return compiler.compile(code, language, workDir);
    }
    
    /**
     * 创建工作目录
     */
    private String createWorkDir(Long submissionId) throws IOException {
        String dirName = submissionId + "_" + UUID.randomUUID().toString().substring(0, 8);
        Path workDirPath = Paths.get(JUDGE_WORK_DIR, dirName);
        Files.createDirectories(workDirPath);
        return workDirPath.toString();
    }
    
    /**
     * 清理工作目录
     */
    private void cleanupWorkDir(String workDir) {
        try {
            Path workDirPath = Paths.get(workDir);
            if (Files.exists(workDirPath)) {
                // 删除目录下的所有文件
                Files.walk(workDirPath)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            log.warn("删除文件失败: {}", path, e);
                        }
                    });
            }
        } catch (Exception e) {
            log.warn("清理工作目录失败: {}", workDir, e);
        }
    }
}
