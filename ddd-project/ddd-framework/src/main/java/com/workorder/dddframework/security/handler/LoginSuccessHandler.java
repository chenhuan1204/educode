package com.workorder.dddframework.security.handler;


import cn.hutool.json.JSONUtil;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.security.model.CustomUserDetails;
import com.workorder.dddframework.security.util.JwtTokenProvider;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * 登录成功处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        log.info("用户登录成功: {} (ID: {})", userDetails.getUsername(), userDetails.getUserId());

        // 生成JWT Token
        String token = jwtTokenProvider.generateToken(userDetails);

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");

        // 返回用户基本信息和token
        LoginResponse loginResponse = new LoginResponse(
                userDetails.getUserId(),
                userDetails.getUsername(),
                userDetails.getNickName(),
                userDetails.getEmail(),
                token,
                jwtTokenProvider.getExpiration(),
                userDetails.getAuthorities().stream()
                        .map(grantedAuthority -> grantedAuthority.getAuthority())
                        .collect(java.util.stream.Collectors.toList())
        );

        Result<LoginResponse> apiResponse = Result.success("登录成功", loginResponse);
        response.getWriter().write(JSONUtil.toJsonStr(apiResponse));
    }

    @lombok.Data
    private static class LoginResponse {
        private final Long userId;
        private final String username;
        private final String nickName;
        private final String email;
        private final String token;
        private final Long expiresIn;
        private final List<String> roles;

        public LoginResponse(Long userId, String username, String nickName, String email, String token, Long expiresIn, List<String> roles) {
            this.userId = userId;
            this.username = username;
            this.nickName = nickName;
            this.email = email;
            this.token = token;
            this.expiresIn = expiresIn;
            this.roles = roles;
        }
    }
}