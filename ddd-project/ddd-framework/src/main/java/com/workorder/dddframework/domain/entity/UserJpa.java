package com.workorder.dddframework.domain.entity;


import com.workorder.dddcore.domain.entity.User;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class UserJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static UserJpa fromDomain(User user) {
        UserJpa userJpa = new UserJpa();
        BeanUtils.copyProperties(user, userJpa);
        return userJpa;
    }

    public User toDomain() {
        User user = new User(this.username, this.email, this.password);
        BeanUtils.copyProperties(this, user);
        return user;
    }
}