package com.workorder.dddframework.domain.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("nick_name")
    private String nickName;

    private String avatar;
    private String password;
    private String email;
    private String mobile;

    // TODO: 数据库表中暂时没有 student_no 字段，待添加后启用
    // @TableField("student_no")
    // private String studentNo;
    @TableField(exist = false)
    private String studentNo;

    @TableField(fill = FieldFill.INSERT)
    private Integer status;

    @TableField("dept_id")
    private Long deptId;

    @TableField("create_by")
    private String createBy;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField("last_update_by")
    private String lastUpdateBy;

    @TableField(value = "last_update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastUpdateTime;

    @TableField(value = "del_flag", fill = FieldFill.INSERT)
    @TableLogic
    private Integer delFlag;

    /**
     * 部门信息
     */
    @TableField(exist = false)
    private SysDept dept;
    // 添加toString方法用于调试
    @Override
    public String toString() {
        return "SysUser{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", nickName='" + nickName + '\'' +
                ", email='" + email + '\'' +
                ", mobile='" + mobile + '\'' +
                ", status=" + status +
                ", createTime=" + createTime +
                ", delFlag=" + delFlag +
                '}';
    }
}