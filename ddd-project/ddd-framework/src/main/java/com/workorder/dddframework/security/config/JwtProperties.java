package com.workorder.dddframework.security.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * JWT 密钥
     */
    private String secret = "workorder-secret-key-2024-spring-boot-3-ddd-project";

    /**
     * JWT 过期时间（毫秒）
     */
    private long expiration = 86400000; // 24小时

    /**
     * Token 前缀
     */
    private String tokenPrefix = "Bearer ";

    /**
     * Header 名称
     */
    private String header = "Authorization";
}