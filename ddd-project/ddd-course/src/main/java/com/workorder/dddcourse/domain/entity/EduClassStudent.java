package com.workorder.dddcourse.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("edu_class_student")
public class EduClassStudent {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 班级ID */
    private Long classId;

    /** 课程ID（用于同一课程唯一约束） */
    private Long courseId;

    /** 用户ID（学生） */
    private Long userId;

    /** 加入时间 */
    private LocalDateTime joinTime;

    /** 创建人 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String lastUpdateBy;

    /** 更新时间 */
    private LocalDateTime lastUpdateTime;

    /** 删除标记（0正常 1删除） */
    @TableLogic
    private Integer delFlag;
}
