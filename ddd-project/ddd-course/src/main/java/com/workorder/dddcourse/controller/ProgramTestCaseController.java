package com.workorder.dddcourse.controller;

import com.workorder.dddcourse.domain.entity.ProgramTestCase;
import com.workorder.dddcourse.service.ProgramTestCaseService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测试用例控制器
 */
@RestController
@RequestMapping("/api/program/testcases")
@RequiredArgsConstructor
@Slf4j
public class ProgramTestCaseController {

    private final ProgramTestCaseService testCaseService;

    /**
     * 查询关卡的所有测试用例
     */
    @GetMapping("/level/{levelId}")
    @Log(module = "闯关系统", content = "查询关卡测试用例", saveResponse = false)
    public Result<List<ProgramTestCase>> getTestCasesByLevel(@PathVariable Long levelId) {
        try {
            List<ProgramTestCase> testCases = testCaseService.getTestCasesByLevelId(levelId);
            return Result.success(testCases);
        } catch (Exception e) {
            log.error("查询测试用例失败", e);
            return Result.error("查询测试用例失败: " + e.getMessage());
        }
    }

    /**
     * 查询关卡的示例测试用例
     */
    @GetMapping("/level/{levelId}/samples")
    @Log(module = "闯关系统", content = "查询关卡示例", saveResponse = false)
    public Result<List<ProgramTestCase>> getSamplesByLevel(@PathVariable Long levelId) {
        try {
            List<ProgramTestCase> samples = testCaseService.getSamplesByLevelId(levelId);
            return Result.success(samples);
        } catch (Exception e) {
            log.error("查询示例测试用例失败", e);
            return Result.error("查询示例测试用例失败: " + e.getMessage());
        }
    }

    /**
     * 创建测试用例
     */
    @PostMapping
    @Log(module = "闯关系统", content = "创建测试用例", saveRequest = true)
    public Result<Boolean> createTestCase(@Valid @RequestBody ProgramTestCase testCase) {
        try {
            boolean result = testCaseService.save(testCase);
            return result ? Result.success(true) : Result.error("创建测试用例失败");
        } catch (Exception e) {
            log.error("创建测试用例失败", e);
            return Result.error("创建测试用例失败: " + e.getMessage());
        }
    }

    /**
     * 批量创建测试用例
     */
    @PostMapping("/batch")
    @Log(module = "闯关系统", content = "批量创建测试用例", saveRequest = true)
    public Result<Boolean> batchCreateTestCases(@Valid @RequestBody List<ProgramTestCase> testCases) {
        try {
            boolean result = testCaseService.batchCreateTestCases(testCases);
            return result ? Result.success(true) : Result.error("批量创建测试用例失败");
        } catch (Exception e) {
            log.error("批量创建测试用例失败", e);
            return Result.error("批量创建测试用例失败: " + e.getMessage());
        }
    }

    /**
     * 更新测试用例
     */
    @PutMapping
    @Log(module = "闯关系统", content = "更新测试用例", saveRequest = true)
    public Result<Boolean> updateTestCase(@Valid @RequestBody ProgramTestCase testCase) {
        try {
            boolean result = testCaseService.updateById(testCase);
            return result ? Result.success(true) : Result.error("更新测试用例失败");
        } catch (Exception e) {
            log.error("更新测试用例失败", e);
            return Result.error("更新测试用例失败: " + e.getMessage());
        }
    }

    /**
     * 删除测试用例
     */
    @DeleteMapping("/{testCaseId}")
    @Log(module = "闯关系统", content = "删除测试用例")
    public Result<Boolean> deleteTestCase(@PathVariable Long testCaseId) {
        try {
            boolean result = testCaseService.removeById(testCaseId);
            return result ? Result.success(true) : Result.error("删除测试用例失败");
        } catch (Exception e) {
            log.error("删除测试用例失败", e);
            return Result.error("删除测试用例失败: " + e.getMessage());
        }
    }
}
