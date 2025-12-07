package com.workorder.dddcourse.controller;

import com.workorder.dddcourse.domain.entity.ProgramProgress;
import com.workorder.dddcourse.service.ProgramProgressService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户进度控制器
 */
@RestController
@RequestMapping("/api/program/progress")
@RequiredArgsConstructor
@Slf4j
public class ProgramProgressController {

    private final ProgramProgressService progressService;

    /**
     * 查询用户在某关卡的进度
     */
    @GetMapping
    @Log(module = "闯关系统", content = "查询用户进度", saveResponse = false)
    public Result<ProgramProgress> getUserProgress(
            @RequestParam Long userId,
            @RequestParam Long levelId) {
        try {
            ProgramProgress progress = progressService.getUserProgress(userId, levelId);
            return Result.success(progress);
        } catch (Exception e) {
            log.error("查询用户进度失败", e);
            return Result.error("查询用户进度失败: " + e.getMessage());
        }
    }

    /**
     * 查询用户的所有进度
     */
    @GetMapping("/all")
    @Log(module = "闯关系统", content = "查询用户所有进度", saveResponse = false)
    public Result<List<ProgramProgress>> getUserAllProgress(@RequestParam Long userId) {
        try {
            List<ProgramProgress> progressList = progressService.getUserAllProgress(userId);
            return Result.success(progressList);
        } catch (Exception e) {
            log.error("查询用户所有进度失败", e);
            return Result.error("查询用户所有进度失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户统计信息
     */
    @GetMapping("/statistics")
    @Log(module = "闯关系统", content = "查询用户统计信息", saveResponse = false)
    public Result<Map<String, Object>> getUserStatistics(@RequestParam Long userId) {
        try {
            Map<String, Object> statistics = progressService.getUserStatistics(userId);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("查询用户统计信息失败", e);
            return Result.error("查询用户统计信息失败: " + e.getMessage());
        }
    }
}
