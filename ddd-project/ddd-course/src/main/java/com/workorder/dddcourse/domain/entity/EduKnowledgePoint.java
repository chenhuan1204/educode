package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 知识点实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("edu_knowledge_point")
public class EduKnowledgePoint {
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 知识点名称
     */
    private String name;

    /**
     * 知识点类型,如目录CATALOG,知识点POINT
     */
    private String type;

    /**
     * 所属课程ID
     */
    private Long courseId;

    /**
     * 父ID
     */
    private String parentId;

    /**
     * 排序号
     */
    private Long orderId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 逻辑删除标记(0:未删除,1:已删除)
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 父名称（非数据库字段）
     */
    @TableField(exist = false)
    private String parentName;

    /**
     * 课程名称（非数据库字段）
     */
    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private List<EduKnowledgePoint> children;
}