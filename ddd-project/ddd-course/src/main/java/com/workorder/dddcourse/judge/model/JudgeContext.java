package com.workorder.dddcourse.judge.model;

import lombok.Data;

/**
 * 判题上下文
 */
@Data
public class JudgeContext {
    
    /**
     * 提交ID
     */
    private Long submissionId;
    
    /**
     * 用户代码
     */
    private String code;
    
    /**
     * 编程语言
     */
    private String language;
    
    /**
     * 时间限制(毫秒)
     */
    private Integer timeLimit;
    
    /**
     * 内存限制(MB)
     */
    private Integer memoryLimit;
    
    /**
     * 测试输入
     */
    private String input;
    
    /**
     * 期望输出
     */
    private String expectedOutput;
}
