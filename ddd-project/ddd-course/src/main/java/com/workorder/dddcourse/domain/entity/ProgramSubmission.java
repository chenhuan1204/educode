package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.workorder.dddcore.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 代码提交记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("program_submission")
public class ProgramSubmission extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 提交ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关卡ID
     */
    @TableField("level_id")
    private Long levelId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 编程语言
     */
    @TableField("language")
    private String language;

    /**
     * 提交代码
     */
    @TableField("code")
    private String code;

    /**
     * 判题状态(0-等待判题, 1-判题中, 2-通过, 3-答案错误, 4-运行错误, 5-编译错误, 6-超时, 7-内存超限)
     */
    @TableField("status")
    private Integer status;

    /**
     * 得分
     */
    @TableField("score")
    private Integer score;

    /**
     * 运行时间(毫秒)
     */
    @TableField("runtime")
    private Integer runtime;

    /**
     * 内存使用(KB)
     */
    @TableField("memory_used")
    private Integer memoryUsed;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 通过的测试用例数
     */
    @TableField("passed_cases")
    private Integer passedCases;

    /**
     * 总测试用例数
     */
    @TableField("total_cases")
    private Integer totalCases;

    /**
     * 判题详情(JSON格式)
     */
    @TableField("judge_detail")
    private String judgeDetail;
}
