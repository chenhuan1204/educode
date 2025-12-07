package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.workorder.dddcourse.domain.dto.CodeSubmitDTO;
import com.workorder.dddcourse.domain.entity.ProgramLevel;
import com.workorder.dddcourse.domain.entity.ProgramSubmission;
import com.workorder.dddcourse.domain.entity.ProgramTestCase;
import com.workorder.dddcourse.domain.vo.ProgramSubmissionVO;
import com.workorder.dddcourse.judge.JudgeEngine;
import com.workorder.dddcourse.judge.enums.JudgeStatus;
import com.workorder.dddcourse.judge.model.JudgeContext;
import com.workorder.dddcourse.judge.model.JudgeResult;
import com.workorder.dddcourse.mapper.ProgramSubmissionMapper;
import com.workorder.dddcourse.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 提交记录Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramSubmissionServiceImpl extends ServiceImpl<ProgramSubmissionMapper, ProgramSubmission>
        implements ProgramSubmissionService {

    private final ProgramSubmissionMapper submissionMapper;
    private final ProgramLevelService levelService;
    private final ProgramTestCaseService testCaseService;
    private final ProgramProgressService progressService;
    private final ProgramRankingService rankingService;
    private final JudgeEngine judgeEngine;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProgramSubmission submitCode(CodeSubmitDTO submitDTO, Long userId, String username) {
        // 验证关卡是否存在
        ProgramLevel level = levelService.getById(submitDTO.getLevelId());
        if (level == null) {
            throw new RuntimeException("关卡不存在");
        }
        if (level.getStatus() == 0) {
            throw new RuntimeException("关卡已禁用");
        }

        // 创建提交记录
        ProgramSubmission submission = new ProgramSubmission();
        submission.setLevelId(submitDTO.getLevelId());
        submission.setUserId(userId);
        submission.setUsername(username);
        submission.setLanguage(submitDTO.getLanguage());
        submission.setCode(submitDTO.getCode());
        submission.setStatus(0); // 等待判题
        submission.setScore(0);
        submission.setCreateTime(LocalDateTime.now());
        submission.setLastUpdateTime(LocalDateTime.now());

        save(submission);

        // 异步判题（这里简化为同步执行）
        judgeSubmission(submission.getId());

        return submission;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void judgeSubmission(Long submissionId) {
        ProgramSubmission submission = getById(submissionId);
        if (submission == null) {
            log.error("提交记录不存在: {}", submissionId);
            return;
        }

        try {
            // 更新状态为判题中
            submission.setStatus(1);
            submission.setLastUpdateTime(LocalDateTime.now());
            updateById(submission);

            // 获取关卡信息
            ProgramLevel level = levelService.getById(submission.getLevelId());
            if (level == null) {
                throw new RuntimeException("关卡不存在");
            }

            // 获取测试用例
            List<ProgramTestCase> testCases = testCaseService.getTestCasesByLevelId(level.getId());
            if (testCases == null || testCases.isEmpty()) {
                throw new RuntimeException("没有测试用例");
            }

            // 执行判题（模拟判题逻辑）
            TestCaseJudgeResult judgeResult = executeJudge(submission, level, testCases);

            // 更新提交结果
            submission.setStatus(judgeResult.getStatus());
            submission.setScore(judgeResult.getScore());
            submission.setRuntime(judgeResult.getRuntime());
            submission.setMemoryUsed(judgeResult.getMemoryUsed());
            submission.setErrorMessage(judgeResult.getErrorMessage());
            submission.setPassedCases(judgeResult.getPassedCases());
            submission.setTotalCases(testCases.size());
            submission.setJudgeDetail(objectMapper.writeValueAsString(judgeResult.getDetails()));
            submission.setLastUpdateTime(LocalDateTime.now());
            updateById(submission);

            // 更新用户进度
            progressService.updateProgress(
                submission.getUserId(),
                submission.getUsername(),
                submission.getLevelId(),
                submission.getScore(),
                submission.getStatus()
            );

            // 更新关卡统计
            levelService.updateLevelStatistics(level.getId());

            // 更新排行榜
            rankingService.updateUserRanking(submission.getUserId());

        } catch (Exception e) {
            log.error("判题失败", e);
            submission.setStatus(4); // 运行错误
            submission.setErrorMessage(e.getMessage());
            submission.setLastUpdateTime(LocalDateTime.now());
            updateById(submission);
        }
    }

    /**
     * 执行判题（使用真实判题引擎）
     */
    private TestCaseJudgeResult executeJudge(ProgramSubmission submission, ProgramLevel level,
                                    List<ProgramTestCase> testCases) {
        TestCaseJudgeResult finalResult = new TestCaseJudgeResult();
        List<Map<String, Object>> details = new ArrayList<>();

        int passedCount = 0;
        long totalRuntime = 0;
        long maxMemory = 0;

        // 代码为空检查
        if (submission.getCode() == null || submission.getCode().trim().isEmpty()) {
            finalResult.setStatus(JudgeStatus.COMPILE_ERROR.getCode());
            finalResult.setErrorMessage("代码为空");
            finalResult.setPassedCases(0);
            finalResult.setScore(0);
            return finalResult;
        }

        // 遍历每个测试用例进行判题
        for (ProgramTestCase testCase : testCases) {
            Map<String, Object> detail = new HashMap<>();
            detail.put("input", testCase.getInput());
            detail.put("expectedOutput", testCase.getExpectedOutput());

            try {
                // 构建判题上下文
                JudgeContext context = new JudgeContext();
                context.setSubmissionId(submission.getId());
                context.setCode(submission.getCode());
                context.setLanguage(submission.getLanguage());
                context.setTimeLimit(level.getTimeLimit());
                context.setMemoryLimit(level.getMemoryLimit());
                context.setInput(testCase.getInput());
                context.setExpectedOutput(testCase.getExpectedOutput());

                // 调用判题引擎
                JudgeResult judgeResult = judgeEngine.judge(context);

                // 记录判题详情
                detail.put("status", judgeResult.getStatus().getMessage());
                detail.put("runtime", judgeResult.getRuntime());
                detail.put("memory", judgeResult.getMemoryUsed());

                if (judgeResult.getPassed()) {
                    passedCount++;
                    totalRuntime += judgeResult.getRuntime() != null ? judgeResult.getRuntime() : 0;
                    maxMemory = Math.max(maxMemory, 
                        judgeResult.getMemoryUsed() != null ? judgeResult.getMemoryUsed() : 0);
                } else {
                    detail.put("errorMessage", judgeResult.getErrorMessage());
                    detail.put("actualOutput", judgeResult.getOutput());
                    
                    // 如果遇到编译错误或系统错误，直接返回
                    if (judgeResult.getStatus() == JudgeStatus.COMPILE_ERROR ||
                        judgeResult.getStatus() == JudgeStatus.SYSTEM_ERROR) {
                        finalResult.setStatus(judgeResult.getStatus().getCode());
                        finalResult.setErrorMessage(judgeResult.getErrorMessage());
                        finalResult.setPassedCases(passedCount);
                        finalResult.setTotalCases(testCases.size());
                        finalResult.setScore(0);
                        finalResult.setDetails(details);
                        return finalResult;
                    }
                }

            } catch (Exception e) {
                log.error("测试用例判题失败", e);
                detail.put("status", "系统错误");
                detail.put("errorMessage", e.getMessage());
            }

            details.add(detail);
        }

        // 设置最终判题结果
        finalResult.setPassedCases(passedCount);
        finalResult.setTotalCases(testCases.size());
        finalResult.setRuntime(testCases.size() > 0 ? (int)(totalRuntime / testCases.size()) : 0);
        finalResult.setMemoryUsed((int)maxMemory);
        finalResult.setDetails(details);

        // 判断最终状态
        if (passedCount == testCases.size()) {
            finalResult.setStatus(JudgeStatus.ACCEPTED.getCode());
            finalResult.setScore(level.getPassScore());
        } else {
            finalResult.setStatus(JudgeStatus.WRONG_ANSWER.getCode());
            finalResult.setScore((int) (level.getPassScore() * passedCount / testCases.size()));
        }

        return finalResult;
    }

    @Override
    public IPage<ProgramSubmissionVO> getUserSubmissionPage(Page<ProgramSubmissionVO> page,
                                                            Long userId, Long levelId, Integer status) {
        return submissionMapper.selectUserSubmissionPage(page, userId, levelId, status);
    }

    @Override
    public IPage<ProgramSubmissionVO> getSubmissionPage(Page<ProgramSubmissionVO> page,
                                                        String username, Long levelId, Integer status) {
        return submissionMapper.selectSubmissionPage(page, username, levelId, status);
    }

    @Override
    public ProgramSubmission getLatestSubmission(Long userId, Long levelId) {
        return submissionMapper.selectLatestSubmission(userId, levelId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejudge(Long submissionId) {
        judgeSubmission(submissionId);
    }

    /**
     * 测试用例判题结果内部类
     */
    private static class TestCaseJudgeResult {
        private Integer status;
        private Integer score;
        private Integer runtime;
        private Integer memoryUsed;
        private String errorMessage;
        private Integer passedCases;
        private Integer totalCases;
        private List<Map<String, Object>> details;

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }

        public Integer getRuntime() {
            return runtime;
        }

        public void setRuntime(Integer runtime) {
            this.runtime = runtime;
        }

        public Integer getMemoryUsed() {
            return memoryUsed;
        }

        public void setMemoryUsed(Integer memoryUsed) {
            this.memoryUsed = memoryUsed;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public Integer getPassedCases() {
            return passedCases;
        }

        public void setPassedCases(Integer passedCases) {
            this.passedCases = passedCases;
        }

        public Integer getTotalCases() {
            return totalCases;
        }

        public void setTotalCases(Integer totalCases) {
            this.totalCases = totalCases;
        }

        public List<Map<String, Object>> getDetails() {
            return details;
        }

        public void setDetails(List<Map<String, Object>> details) {
            this.details = details;
        }
    }
}
