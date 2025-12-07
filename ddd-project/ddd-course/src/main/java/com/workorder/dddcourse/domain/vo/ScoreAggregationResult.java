package com.workorder.dddcourse.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成绩聚合结果
 */
@Data
public class ScoreAggregationResult {
    
    private Integer bestScore;
    
    private Double avgScore;
    
    private Integer submitCount;
    
    private LocalDateTime lastSubmitTime;
}
