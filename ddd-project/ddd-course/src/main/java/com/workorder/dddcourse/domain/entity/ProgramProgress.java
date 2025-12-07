package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.workorder.dddcore.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户闯关进度实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("program_progress")
public class ProgramProgress extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 进度ID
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
     * 关卡ID
     */
    @TableField("level_id")
    private Long levelId;

    /**
     * 是否通过(0-未通过, 1-已通过)
     */
    @TableField("is_passed")
    private Integer isPassed;

    /**
     * 最高分数
     */
    @TableField("best_score")
    private Integer bestScore;

    /**
     * 提交次数
     */
    @TableField("submit_count")
    private Integer submitCount;

    /**
     * 通过时间
     */
    @TableField("pass_time")
    private LocalDateTime passTime;

    /**
     * 最后提交时间
     */
    @TableField("last_submit_time")
    private LocalDateTime lastSubmitTime;
}
