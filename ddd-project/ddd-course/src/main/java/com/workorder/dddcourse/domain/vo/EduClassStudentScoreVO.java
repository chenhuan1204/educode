package com.workorder.dddcourse.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级学生成绩视图对象
 * 包含学生基本信息与成绩
 */
@Data
public class EduClassStudentScoreVO {
    
    private Long userId;
    
    // TODO: 数据库表中暂时没有 student_no 字段
    // private String studentNo;
    
    private String userName;
    
    private String deptName;
    
    private Long levelId;
    
    private String levelName;
    
    private Integer bestScore;
    
    private Double avgScore;
    
    private Integer submitCount;
    
    private Integer finalScore;
    
    private LocalDateTime lastSubmitTime;
}
