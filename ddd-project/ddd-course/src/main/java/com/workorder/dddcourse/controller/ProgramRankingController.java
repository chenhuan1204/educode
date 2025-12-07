package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.ProgramRanking;
import com.workorder.dddcourse.service.ProgramRankingService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 排行榜控制器
 */
@RestController
@RequestMapping("/api/program/ranking")
@RequiredArgsConstructor
@Slf4j
public class ProgramRankingController {

    private final ProgramRankingService rankingService;

    /**
     * 分页查询排行榜
     */
    @GetMapping("/page")
    @Log(module = "闯关系统", content = "分页查询排行榜", saveResponse = false)
    public Result<IPage<ProgramRanking>> getRankingPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username) {
        try {
            Page<ProgramRanking> page = new Page<>(pageNum, pageSize);
            IPage<ProgramRanking> result = rankingService.getRankingPage(page, username);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询排行榜失败", e);
            return Result.error("查询排行榜失败: " + e.getMessage());
        }
    }

    /**
     * 查询Top N排行榜
     */
    @GetMapping("/top")
    @Log(module = "闯关系统", content = "查询Top排行榜", saveResponse = false)
    public Result<List<ProgramRanking>> getTopRankings(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<ProgramRanking> rankings = rankingService.getTopRankings(limit);
            return Result.success(rankings);
        } catch (Exception e) {
            log.error("查询Top排行榜失败", e);
            return Result.error("查询Top排行榜失败: " + e.getMessage());
        }
    }

    /**
     * 刷新排行榜(管理员)
     */
    @PostMapping("/refresh")
    @Log(module = "闯关系统", content = "刷新排行榜")
    public Result<Boolean> refreshRanking() {
        try {
            rankingService.refreshRanking();
            return Result.success(true);
        } catch (RuntimeException e) {
            log.error("刷新排行榜失败", e);
            return Result.error(e.getMessage());
        }
    }
}
