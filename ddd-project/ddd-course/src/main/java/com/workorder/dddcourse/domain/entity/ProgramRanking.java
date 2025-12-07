package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.workorder.dddcore.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 积分排行榜实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("program_ranking")
public class ProgramRanking extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 排行ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 真实姓名
     */
    @TableField("real_name")
    private String realName;

    /**
     * 总积分
     */
    @TableField("total_score")
    private Integer totalScore;

    /**
     * 通过关卡数
     */
    @TableField("passed_levels")
    private Integer passedLevels;

    /**
     * 提交总数
     */
    @TableField("total_submissions")
    private Integer totalSubmissions;

    /**
     * 通过率(百分比)
     */
    @TableField("pass_rate")
    private Double passRate;

    /**
     * 排名
     */
    @TableField("rank_no")
    private Integer rankNo;
}
