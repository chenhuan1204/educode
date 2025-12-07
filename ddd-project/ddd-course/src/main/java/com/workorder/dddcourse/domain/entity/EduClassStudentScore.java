package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("edu_class_student_score")
public class EduClassStudentScore {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long classId;
    private Long userId;
    private Long levelId;

    private Integer bestScore;
    private Double avgScore;
    private Integer submitCount;
    private Integer finalScore; // 合并后的最终成绩
    private LocalDateTime lastSubmitTime;

    private LocalDateTime createTime;
    private LocalDateTime lastUpdateTime;
}
