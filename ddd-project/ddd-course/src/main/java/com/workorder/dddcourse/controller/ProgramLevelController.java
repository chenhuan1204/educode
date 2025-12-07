package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.ProgramLevel;
import com.workorder.dddcourse.domain.vo.ProgramLevelDetailVO;
import com.workorder.dddcourse.service.ProgramLevelService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 程序设计关卡控制器
 */
@RestController
@RequestMapping("/api/program/levels")
@RequiredArgsConstructor
@Slf4j
public class ProgramLevelController {

    private final ProgramLevelService levelService;

    /**
     * 分页查询关卡列表
     */
    @GetMapping("/page")
    @Log(module = "闯关系统", content = "分页查询关卡列表", saveResponse = false)
    public Result<IPage<ProgramLevel>> getLevelPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        try {
            Page<ProgramLevel> page = new Page<>(pageNum, pageSize);
            IPage<ProgramLevel> result = levelService.getLevelPage(page, language, difficulty, category, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询关卡列表失败", e);
            return Result.error("查询关卡列表失败: " + e.getMessage());
        }
    }

    /**
     * 查询关卡详情(包含用户进度)
     */
    @GetMapping("/{levelId}")
    @Log(module = "闯关系统", content = "查询关卡详情", saveResponse = false)
    public Result<ProgramLevelDetailVO> getLevelDetail(
            @PathVariable Long levelId,
            @RequestParam(required = false) Long userId) {
        try {
            ProgramLevelDetailVO detail = levelService.getLevelDetailWithProgress(levelId, userId);
            if (detail == null) {
                return Result.error("关卡不存在");
            }
            return Result.success(detail);
        } catch (Exception e) {
            log.error("查询关卡详情失败", e);
            return Result.error("查询关卡详情失败: " + e.getMessage());
        }
    }

    /**
     * 根据语言查询所有启用的关卡
     */
    @GetMapping("/enabled")
    @Log(module = "闯关系统", content = "查询启用的关卡列表", saveResponse = false)
    public Result<List<ProgramLevel>> getEnabledLevels(@RequestParam(required = false) String language) {
        try {
            List<ProgramLevel> levels = levelService.getEnabledLevelsByLanguage(language);
            return Result.success(levels);
        } catch (Exception e) {
            log.error("查询启用的关卡失败", e);
            return Result.error("查询启用的关卡失败: " + e.getMessage());
        }
    }

    /**
     * 创建关卡
     */
    @PostMapping
    @Log(module = "闯关系统", content = "创建关卡", saveRequest = true, saveResponse = true)
    public Result<Boolean> createLevel(@Valid @RequestBody ProgramLevel level) {
        try {
            boolean result = levelService.createLevel(level);
            return result ? Result.success(true) : Result.error("创建关卡失败");
        } catch (RuntimeException e) {
            log.error("创建关卡失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新关卡
     */
    @PutMapping
    @Log(module = "闯关系统", content = "更新关卡", saveRequest = true, saveResponse = true)
    public Result<Boolean> updateLevel(@Valid @RequestBody ProgramLevel level) {
        try {
            boolean result = levelService.updateLevel(level);
            return result ? Result.success(true) : Result.error("更新关卡失败");
        } catch (RuntimeException e) {
            log.error("更新关卡失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除关卡
     */
    @DeleteMapping("/{levelId}")
    @Log(module = "闯关系统", content = "删除关卡")
    public Result<Boolean> deleteLevel(@PathVariable Long levelId) {
        try {
            boolean result = levelService.deleteLevel(levelId);
            return result ? Result.success(true) : Result.error("删除关卡失败");
        } catch (RuntimeException e) {
            log.error("删除关卡失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 启用关卡
     */
    @PostMapping("/{levelId}/enable")
    @Log(module = "闯关系统", content = "启用关卡")
    public Result<Boolean> enableLevel(@PathVariable Long levelId) {
        try {
            boolean result = levelService.updateLevelStatus(levelId, 1);
            return result ? Result.success(true) : Result.error("启用关卡失败");
        } catch (RuntimeException e) {
            log.error("启用关卡失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 禁用关卡
     */
    @PostMapping("/{levelId}/disable")
    @Log(module = "闯关系统", content = "禁用关卡")
    public Result<Boolean> disableLevel(@PathVariable Long levelId) {
        try {
            boolean result = levelService.updateLevelStatus(levelId, 0);
            return result ? Result.success(true) : Result.error("禁用关卡失败");
        } catch (RuntimeException e) {
            log.error("禁用关卡失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查关卡编码是否唯一
     */
    @GetMapping("/checkCodeUnique")
    @Log(module = "闯关系统", content = "检查关卡编码唯一性", saveResponse = false)
    public Result<Boolean> checkCodeUnique(
            @RequestParam String levelCode,
            @RequestParam(required = false) Long levelId) {
        try {
            boolean isUnique = levelService.checkLevelCodeUnique(levelCode, levelId);
            return Result.success(isUnique);
        } catch (Exception e) {
            log.error("检查关卡编码失败", e);
            return Result.error("检查关卡编码失败: " + e.getMessage());
        }
    }
}
