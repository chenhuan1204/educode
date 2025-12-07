package com.workorder.dddcourse.judge.enums;

/**
 * 判题状态枚举
 */
public enum JudgeStatus {
    
    PENDING(0, "等待判题"),
    JUDGING(1, "判题中"),
    ACCEPTED(2, "通过"),
    WRONG_ANSWER(3, "答案错误"),
    RUNTIME_ERROR(4, "运行错误"),
    COMPILE_ERROR(5, "编译错误"),
    TIME_LIMIT_EXCEEDED(6, "超时"),
    MEMORY_LIMIT_EXCEEDED(7, "内存超限"),
    SYSTEM_ERROR(8, "系统错误");
    
    private final Integer code;
    private final String message;
    
    JudgeStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public static JudgeStatus fromCode(Integer code) {
        for (JudgeStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return SYSTEM_ERROR;
    }
}
