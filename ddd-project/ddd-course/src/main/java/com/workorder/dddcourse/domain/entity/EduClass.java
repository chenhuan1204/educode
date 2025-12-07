package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("edu_class")
public class EduClass {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 班级名称
     */
    @NotBlank(message = "班级名称不能为空")
    private String name;

    /**
     * 班级编码
     */
    private String code;

    /**
     * 授课教师
     */
    private String teacher;

    /**
     * 状态（1正常 0停用）
     */
    private Integer status;

    /**
     * 开班日期
     */
    private LocalDate startDate;

    /**
     * 结课日期
     */
    private LocalDate endDate;

    /**
     * 容量
     */
    private Integer capacity = 50; // 默认容量为50

    /**
     * 已报名人数
     */
    private Integer enrollCount;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    private String lastUpdateBy;

    /**
     * 更新时间
     */
    private LocalDateTime lastUpdateTime;

    /**
     * 删除标记（0正常 1删除）
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 课程名称（关联查询用）
     */
    @TableField(exist = false)
    private String courseName;
}