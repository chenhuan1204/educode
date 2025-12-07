package com.workorder.dddcourse.judge.model;

import lombok.Data;

/**
 * 编译结果
 */
@Data
public class CompileResult {
    
    /**
     * 是否编译成功
     */
    private boolean success;
    
    /**
     * 编译后的可执行文件路径
     */
    private String executablePath;
    
    /**
     * 编译错误信息
     */
    private String errorMessage;
    
    /**
     * 编译耗时(毫秒)
     */
    private Long compileTime;
    
    public static CompileResult success(String executablePath, Long compileTime) {
        CompileResult result = new CompileResult();
        result.setSuccess(true);
        result.setExecutablePath(executablePath);
        result.setCompileTime(compileTime);
        return result;
    }
    
    public static CompileResult fail(String errorMessage) {
        CompileResult result = new CompileResult();
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        return result;
    }
}
