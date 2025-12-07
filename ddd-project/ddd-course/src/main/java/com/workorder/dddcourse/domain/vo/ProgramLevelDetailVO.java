package com.workorder.dddcourse.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 关卡详情VO(包含测试用例)
 */
@Data
public class ProgramLevelDetailVO {
    
    private Long id;
    private String levelCode;
    private String levelName;
    private String description;
    private String language;
    private Integer difficulty;
    private String category;
    private String content;
    private String inputDescription;
    private String outputDescription;
    private String sampleInput;
    private String sampleOutput;
    private String hint;
    private Integer timeLimit;
    private Integer memoryLimit;
    private Integer passScore;
    private Integer sortOrder;
    private Integer status;
    private Integer passCount;
    private Integer submitCount;
    private LocalDateTime createTime;
    
    /**
     * 用户是否已通过
     */
    private Boolean userPassed;
    
    /**
     * 用户最高分数
     */
    private Integer userBestScore;
    
    /**
     * 用户提交次数
     */
    private Integer userSubmitCount;
}
