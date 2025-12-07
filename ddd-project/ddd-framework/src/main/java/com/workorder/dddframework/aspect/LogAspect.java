package com.workorder.dddframework.aspect;

import cn.hutool.json.JSONUtil;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddframework.domain.entity.SysLog;
import com.workorder.dddframework.security.service.ISysLogService;
import com.workorder.dddframework.security.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final ISysLogService sysLogService;

    @Pointcut("@annotation(com.workorder.dddcore.common.anotation.Log)")
    public void logPointCut() {
    }

    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            // 异步保存日志
            saveLog(joinPoint, result, exception, executionTime);
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, Object result, Exception exception, long executionTime) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Log logAnnotation = method.getAnnotation(Log.class);

            if (logAnnotation == null) {
                return;
            }

            SysLog sysLog = new SysLog();
            sysLog.setExecutionTime(executionTime);
            sysLog.setCreateTime(LocalDateTime.now());

            // 设置模块和内容
            sysLog.setModule(logAnnotation.module());
            sysLog.setContent(logAnnotation.content());

            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                sysLog.setRequestMethod(request.getMethod());
                sysLog.setRequestUrl(request.getRequestURI());
                sysLog.setIp(getClientIP(request));

                // 设置浏览器和系统信息
                setBrowserAndOsInfo(sysLog, request);
            }

            // 设置方法信息
            sysLog.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName());

            // 设置请求参数
            if (logAnnotation.saveRequest()) {
                String requestParams = getRequestParams(joinPoint.getArgs());
                sysLog.setRequestParams(requestParams);
            }

            // 设置响应参数
            if (logAnnotation.saveResponse() && result != null) {
                String responseContent = JSONUtil.toJsonStr(result);
                // 限制响应内容长度，避免过长
                if (responseContent.length() > 5000) {
                    responseContent = responseContent.substring(0, 5000) + "...(截断)";
                }
                sysLog.setResponseContent(responseContent);
            }

            // 设置操作用户
            SecurityUtils.getCurrentUsername().ifPresent(username -> {
                // 这里需要根据用户名获取用户ID
                SecurityUtils.getCurrentUserId().ifPresent(userId -> {
                    sysLog.setCreateBy(userId);
                });
            });

            // 保存日志
            if (logAnnotation.async()) {
                sysLogService.asyncSaveLog(sysLog);
            } else {
                sysLogService.saveLog(sysLog);
            }
        } catch (Exception e) {
            log.error("保存操作日志异常: {}", e.getMessage());
        }
    }

    private String getRequestParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }

        StringBuilder params = new StringBuilder();
        for (Object arg : args) {
            // 跳过文件参数
            if (arg instanceof MultipartFile) {
                params.append("[文件] ");
                continue;
            }
            try {
                String paramStr = JSONUtil.toJsonStr(arg);
                params.append(paramStr).append(" ");
            } catch (Exception e) {
                params.append(arg).append(" ");
            }
        }

        String result = params.toString().trim();
        // 限制参数长度
        if (result.length() > 2000) {
            result = result.substring(0, 2000) + "...(截断)";
        }
        return result;
    }

    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int index = ip.indexOf(",");
            if (index != -1) {
                ip = ip.substring(0, index);
            }
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private void setBrowserAndOsInfo(SysLog sysLog, HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            return;
        }

        // 简单的浏览器和系统检测（实际项目中可以使用更复杂的解析库）
        if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
            sysLog.setBrowser("IE");
        } else if (userAgent.contains("Edg")) {
            sysLog.setBrowser("Edge");
        } else if (userAgent.contains("Chrome")) {
            sysLog.setBrowser("Chrome");
        } else if (userAgent.contains("Firefox")) {
            sysLog.setBrowser("Firefox");
        } else if (userAgent.contains("Safari")) {
            sysLog.setBrowser("Safari");
        } else {
            sysLog.setBrowser("Other");
        }

        if (userAgent.contains("Windows")) {
            sysLog.setOs("Windows");
        } else if (userAgent.contains("Mac")) {
            sysLog.setOs("Mac OS");
        } else if (userAgent.contains("Linux")) {
            sysLog.setOs("Linux");
        } else if (userAgent.contains("Android")) {
            sysLog.setOs("Android");
        } else if (userAgent.contains("iOS") || userAgent.contains("iPhone")) {
            sysLog.setOs("iOS");
        } else {
            sysLog.setOs("Other");
        }

        // 设置浏览器版本（简化版）
        if (sysLog.getBrowser().equals("Chrome") && userAgent.contains("Chrome/")) {
            int start = userAgent.indexOf("Chrome/") + 7;
            int end = userAgent.indexOf(" ", start);
            if (end == -1) end = userAgent.length();
            sysLog.setBrowserVersion(userAgent.substring(start, end));
        }
    }
}