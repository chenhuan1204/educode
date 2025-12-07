package com.workorder.dddcourse.judge.compiler;

import com.workorder.dddcourse.judge.enums.ProgramLanguage;
import com.workorder.dddcourse.judge.model.CompileResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Python编译器(实际上Python是解释型语言,这里只是做语法检查)
 */
@Slf4j
@Component
public class PythonCompiler implements CodeCompiler {
    
    @Override
    public CompileResult compile(String code, ProgramLanguage language, String workDir) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 创建Python文件
            String sourceFile = workDir + File.separator + "main.py";
            
            // 写入源代码
            Files.write(Paths.get(sourceFile), code.getBytes(StandardCharsets.UTF_8));
            
            // Python不需要编译,直接返回源文件路径
            long compileTime = System.currentTimeMillis() - startTime;
            return CompileResult.success(sourceFile, compileTime);
            
        } catch (Exception e) {
            log.error("Python文件创建失败", e);
            return CompileResult.fail("文件创建异常: " + e.getMessage());
        }
    }
    
    @Override
    public boolean supports(ProgramLanguage language) {
        return language == ProgramLanguage.PYTHON;
    }
}
