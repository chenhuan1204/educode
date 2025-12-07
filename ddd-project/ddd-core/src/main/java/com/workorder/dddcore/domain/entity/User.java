package com.workorder.dddcore.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.status = 1;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    public void updateEmail(String email) {
        this.email = email;
        this.updateTime = LocalDateTime.now();
    }

    public void deactivate() {
        this.status = 0;
        this.updateTime = LocalDateTime.now();
    }
}