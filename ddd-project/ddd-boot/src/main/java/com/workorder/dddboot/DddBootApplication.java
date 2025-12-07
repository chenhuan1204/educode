package com.workorder.dddboot;

import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.annotation.MapperScans;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(scanBasePackages = {"com.workorder"})
@EntityScan(basePackages = "com.workorder.*.domain.entity")
@EnableJpaRepositories(basePackages = "com.workorder.*.mapper")
@MapperScans({
        @MapperScan(basePackages = "com.workorder.*.mapper"),
        @MapperScan(basePackages = "com.workorder.dddframework.oss.mapper"),
})
@EnableAsync
public class DddBootApplication {
    public static void main(String[] args) {
        SpringApplication.run(DddBootApplication.class, args);
    }
}