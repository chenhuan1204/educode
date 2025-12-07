package com.workorder.dddcourse.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 提交记录VO
 */
@Data
public class ProgramSubmissionVO {
    
    private Long id;
    private Long levelId;
    private String levelName;
    private Long userId;
    private String username;
    private String language;
    private String code;
    private Integer status;
    private String statusText;
    private Integer score;
    private Integer runtime;
    private Integer memoryUsed;
    private String errorMessage;
    private Integer passedCases;
    private Integer totalCases;
    private String judgeDetail;
    private LocalDateTime createTime;
}
