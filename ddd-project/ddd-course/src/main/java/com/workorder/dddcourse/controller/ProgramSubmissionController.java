package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.dto.CodeSubmitDTO;
import com.workorder.dddcourse.domain.entity.ProgramSubmission;
import com.workorder.dddcourse.domain.vo.ProgramSubmissionVO;
import com.workorder.dddcourse.service.ProgramSubmissionService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 代码提交控制器
 */
@RestController
@RequestMapping("/api/program/submissions")
@RequiredArgsConstructor
@Slf4j
public class ProgramSubmissionController {

    private final ProgramSubmissionService submissionService;

    /**
     * 提交代码
     */
    @PostMapping("/submit")
    @Log(module = "闯关系统", content = "提交代码", saveRequest = true, saveResponse = true)
    public Result<ProgramSubmission> submitCode(
            @Valid @RequestBody CodeSubmitDTO submitDTO,
            @RequestParam Long userId,
            @RequestParam String username) {
        try {
            ProgramSubmission submission = submissionService.submitCode(submitDTO, userId, username);
            return Result.success(submission);
        } catch (RuntimeException e) {
            log.error("代码提交失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询用户提交记录(分页)
     */
    @GetMapping("/user")
    @Log(module = "闯关系统", content = "查询用户提交记录", saveResponse = false)
    public Result<IPage<ProgramSubmissionVO>> getUserSubmissions(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long levelId,
            @RequestParam(required = false) Integer status) {
        try {
            Page<ProgramSubmissionVO> page = new Page<>(pageNum, pageSize);
            IPage<ProgramSubmissionVO> result = submissionService.getUserSubmissionPage(
                page, userId, levelId, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询用户提交记录失败", e);
            return Result.error("查询用户提交记录失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有提交记录(管理员,分页)
     */
    @GetMapping("/all")
    @Log(module = "闯关系统", content = "查询所有提交记录", saveResponse = false)
    public Result<IPage<ProgramSubmissionVO>> getAllSubmissions(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long levelId,
            @RequestParam(required = false) Integer status) {
        try {
            Page<ProgramSubmissionVO> page = new Page<>(pageNum, pageSize);
            IPage<ProgramSubmissionVO> result = submissionService.getSubmissionPage(
                page, username, levelId, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询所有提交记录失败", e);
            return Result.error("查询所有提交记录失败: " + e.getMessage());
        }
    }

    /**
     * 查询提交详情
     */
    @GetMapping("/{submissionId}")
    @Log(module = "闯关系统", content = "查询提交详情", saveResponse = false)
    public Result<ProgramSubmission> getSubmissionDetail(@PathVariable Long submissionId) {
        try {
            ProgramSubmission submission = submissionService.getById(submissionId);
            if (submission == null) {
                return Result.error("提交记录不存在");
            }
            return Result.success(submission);
        } catch (Exception e) {
            log.error("查询提交详情失败", e);
            return Result.error("查询提交详情失败: " + e.getMessage());
        }
    }

    /**
     * 重新判题
     */
    @PostMapping("/{submissionId}/rejudge")
    @Log(module = "闯关系统", content = "重新判题", saveRequest = true)
    public Result<Boolean> rejudge(@PathVariable Long submissionId) {
        try {
            submissionService.rejudge(submissionId);
            return Result.success(true);
        } catch (RuntimeException e) {
            log.error("重新判题失败", e);
            return Result.error(e.getMessage());
        }
    }
}
