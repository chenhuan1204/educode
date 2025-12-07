package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.workorder.dddcore.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 程序设计闯关关卡实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("program_level")
public class ProgramLevel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 关卡ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关卡编号
     */
    @TableField("level_code")
    private String levelCode;

    /**
     * 关卡名称
     */
    @TableField("level_name")
    private String levelName;

    /**
     * 关卡描述
     */
    @TableField("description")
    private String description;

    /**
     * 编程语言(C++, Java, Python, JavaScript等)
     */
    @TableField("language")
    private String language;

    /**
     * 难度级别(1-简单, 2-中等, 3-困难, 4-专家)
     */
    @TableField("difficulty")
    private Integer difficulty;

    /**
     * 分类(算法、数据结构、面向对象等)
     */
    @TableField("category")
    private String category;

    /**
     * 题目内容(详细描述)
     */
    @TableField("content")
    private String content;

    /**
     * 输入说明
     */
    @TableField("input_description")
    private String inputDescription;

    /**
     * 输出说明
     */
    @TableField("output_description")
    private String outputDescription;

    /**
     * 示例输入
     */
    @TableField("sample_input")
    private String sampleInput;

    /**
     * 示例输出
     */
    @TableField("sample_output")
    private String sampleOutput;

    /**
     * 提示信息
     */
    @TableField("hint")
    private String hint;

    /**
     * 时间限制(毫秒)
     */
    @TableField("time_limit")
    private Integer timeLimit;

    /**
     * 内存限制(MB)
     */
    @TableField("memory_limit")
    private Integer memoryLimit;

    /**
     * 通过积分
     */
    @TableField("pass_score")
    private Integer passScore;

    /**
     * 顺序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态(0-禁用, 1-启用)
     */
    @TableField("status")
    private Integer status;

    /**
     * 通过人数
     */
    @TableField("pass_count")
    private Integer passCount;

    /**
     * 提交人数
     */
    @TableField("submit_count")
    private Integer submitCount;
}
