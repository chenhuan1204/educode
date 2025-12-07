package com.workorder.dddframework.controller;

import cn.hutool.core.util.StrUtil;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.api.model.User;
import com.workorder.dddframework.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<Result<?>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            if (StrUtil.isBlank(request.getName()) || StrUtil.isBlank(request.getPassword())) {
                return ResponseEntity.ok(Result.error("用户名和密码不能为空"));
            }

            User user = userService.registerUser(
                    request.getName(),
                    request.getNickName(),
                    request.getPassword(),
                    request.getEmail(),
                    request.getMobile()
            );
            return ResponseEntity.ok(Result.success("注册成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Result.error(e.getMessage()));
        }
    }

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "用户名不能为空")
        private String name;

        private String nickName;

        @NotBlank(message = "密码不能为空")
        private String password;

        private String email;
        private String mobile;
    }
}