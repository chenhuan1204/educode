package com.workorder.dddcourse.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 知识项统一VO类（用于混合查询知识目录和知识点）
 */
@Data
public class KnowledgeItemVO {
    
    /**
     * 唯一标识
     */
    private Long id;
    
    /**
     * 名称（目录名称或知识点名称）
     */
    private String name;
    
    /**
     * 类型标记：CATALOG-目录，POINT-知识点
     */
    private String type;
    
    /**
     * 所属课程ID
     */
    private Long courseId;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 所属目录ID（仅知识点有）
     */
    private Long catalogId;
    
    /**
     * 目录名称（仅知识点有）
     */
    private String catalogName;
    
    /**
     * 父级目录ID（仅目录有）
     */
    private Long parentId;
    
    /**
     * 父级目录名称（仅目录有）
     */
    private String parentName;
    
    /**
     * 排序号
     */
    private Integer orderId;
    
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
}