package com.workorder.dddframework.controller;

import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.security.model.CustomUserDetails;
import com.workorder.dddframework.security.util.JwtTokenProvider;
import com.workorder.dddframework.security.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class TokenController {

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 刷新Token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<Result<String>> refreshToken() {
        // 从安全上下文中获取当前用户
        CustomUserDetails userDetails = SecurityUtils.getCurrentUser()
                .orElseThrow(() -> new RuntimeException("用户未登录"));

        // 生成新的Token
        String newToken = jwtTokenProvider.generateToken(userDetails);

        return ResponseEntity.ok(Result.success("Token刷新成功", newToken));
    }

    /**
     * 验证Token有效性
     */
    @PostMapping("/validate-token")
    public ResponseEntity<Result<Boolean>> validateToken() {
        boolean isValid = SecurityUtils.isAuthenticated();
        return ResponseEntity.ok(Result.success("Token验证成功", isValid));
    }
}