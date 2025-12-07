package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("edu_course")
public class EduCourse {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 课程名称
     */
    @NotBlank(message = "课程名称不能为空")
    private String name;

    /**
     * 课程编码
     */
    private String code;

    /**
     * 所属单位ID
     */
    private Long deptId;

    /**
     * 负责人
     */
    private String leader;

    /**
     * 课程图片
     */
    private String image;

    /**
     * 课程性质
     */
    private String courseType;

    /**
     * 课程描述
     */
    private String description;

    /**
     * 状态（1正常 0停用）
     */
    private Integer status;

    /**
     * 学分
     */
    private BigDecimal credit;

    /**
     * 学时
     */
    private Integer hours;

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
     * 所属单位名称
     */
    @TableField(exist = false)
    private String deptName;
}