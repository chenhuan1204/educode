package com.workorder.dddframework.api.model;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class User {
    private Long id;
    private String name;
    private String nickName;
    private String avatar;
    private String password;
    private String email;
    private String mobile;
    private Integer status;
    private Long deptId;
    private String createBy;
    private LocalDateTime createTime;
    private String lastUpdateBy;
    private LocalDateTime lastUpdateTime;
    private Integer delFlag;

    public User(String name, String nickName, String password, String email, String mobile) {
        this.name = name;
        this.nickName = nickName;
        this.password = password;
        this.email = email;
        this.mobile = mobile;
        this.status = 1; // 默认启用
        this.delFlag = 0; // 未删除
        this.createTime = LocalDateTime.now();
        this.lastUpdateTime = LocalDateTime.now();
    }

    public void updateProfile(String nickName, String avatar, String email, String mobile) {
        this.nickName = nickName;
        this.avatar = avatar;
        this.email = email;
        this.mobile = mobile;
        this.lastUpdateTime = LocalDateTime.now();
    }

    public void changePassword(String newPassword) {
        this.password = newPassword;
        this.lastUpdateTime = LocalDateTime.now();
    }

    public void deactivate() {
        this.status = 0;
        this.lastUpdateTime = LocalDateTime.now();
    }

    public void activate() {
        this.status = 1;
        this.lastUpdateTime = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == 1;
    }
}