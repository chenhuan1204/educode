package com.workorder.dddcourse.judge.model;

import com.workorder.dddcourse.judge.enums.JudgeStatus;
import lombok.Data;

/**
 * 判题结果
 */
@Data
public class JudgeResult {
    
    /**
     * 判题状态
     */
    private JudgeStatus status;
    
    /**
     * 实际输出
     */
    private String output;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 运行时间(毫秒)
     */
    private Long runtime;
    
    /**
     * 内存使用(KB)
     */
    private Long memoryUsed;
    
    /**
     * 是否通过
     */
    private Boolean passed;
    
    public static JudgeResult success(String output, Long runtime, Long memoryUsed) {
        JudgeResult result = new JudgeResult();
        result.setStatus(JudgeStatus.ACCEPTED);
        result.setOutput(output);
        result.setRuntime(runtime);
        result.setMemoryUsed(memoryUsed);
        result.setPassed(true);
        return result;
    }
    
    public static JudgeResult fail(JudgeStatus status, String errorMessage) {
        JudgeResult result = new JudgeResult();
        result.setStatus(status);
        result.setErrorMessage(errorMessage);
        result.setPassed(false);
        return result;
    }
}
