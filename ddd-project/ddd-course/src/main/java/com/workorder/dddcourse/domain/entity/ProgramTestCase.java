package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.workorder.dddcore.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 测试用例实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("program_test_case")
public class ProgramTestCase extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 测试用例ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关卡ID
     */
    @TableField("level_id")
    private Long levelId;

    /**
     * 测试输入
     */
    @TableField("input")
    private String input;

    /**
     * 期望输出
     */
    @TableField("expected_output")
    private String expectedOutput;

    /**
     * 是否为示例(0-否, 1-是)
     */
    @TableField("is_sample")
    private Integer isSample;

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
}
