package com.workorder.dddcourse.judge.model;

import lombok.Data;

/**
 * 执行结果
 */
@Data
public class ExecuteResult {
    
    /**
     * 是否执行成功
     */
    private boolean success;
    
    /**
     * 标准输出
     */
    private String output;
    
    /**
     * 错误输出
     */
    private String errorOutput;
    
    /**
     * 退出码
     */
    private Integer exitCode;
    
    /**
     * 运行时间(毫秒)
     */
    private Long runtime;
    
    /**
     * 内存使用(KB)
     */
    private Long memoryUsed;
    
    /**
     * 是否超时
     */
    private boolean timeout;
    
    /**
     * 是否内存超限
     */
    private boolean memoryExceeded;
}
