package com.workorder.dddcourse.domain.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 代码提交DTO
 */
@Data
public class CodeSubmitDTO {
    
    /**
     * 关卡ID
     */
    @NotNull(message = "关卡ID不能为空")
    private Long levelId;
    
    /**
     * 编程语言
     */
    @NotBlank(message = "编程语言不能为空")
    private String language;
    
    /**
     * 提交代码
     */
    @NotBlank(message = "提交代码不能为空")
    private String code;
}
