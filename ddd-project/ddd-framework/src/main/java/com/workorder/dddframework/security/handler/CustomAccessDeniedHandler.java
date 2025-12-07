package com.workorder.dddframework.security.handler;


import cn.hutool.json.JSONUtil;
import com.workorder.dddcore.common.model.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
/**
 * 自定义访问拒绝处理程序
 */
@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        log.warn("权限不足访问: {} by {}", request.getRequestURI(), request.getRemoteUser());

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");

        Result<String> apiResponse = Result.error(403, "权限不足: " + accessDeniedException.getMessage());
        response.getWriter().write(JSONUtil.toJsonStr(apiResponse));
    }
}