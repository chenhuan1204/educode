package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.service.EduClassStudentScoreService;
import com.workorder.dddframework.security.util.SecurityUtils;
import com.workorder.dddcourse.domain.entity.EduClassStudentScore;
import com.workorder.dddcourse.mapper.EduClassStudentMapper;
import com.workorder.dddcourse.mapper.EduClassStudentScoreMapper;
import com.workorder.dddcourse.domain.vo.EduClassStudentScoreVO;
import com.workorder.dddcourse.domain.vo.ScoreAggregationResult;
import com.workorder.dddcourse.mapper.ProgramSubmissionMapper;
import com.workorder.dddcourse.domain.entity.ProgramSubmission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EduClassStudentScoreServiceImpl extends ServiceImpl<EduClassStudentScoreMapper, EduClassStudentScore>
        implements EduClassStudentScoreService {

    private final EduClassStudentScoreMapper scoreMapper;
    private final EduClassStudentMapper classStudentMapper;
    private final ProgramSubmissionMapper submissionMapper;

    @Override
    public IPage<EduClassStudentScoreVO> getScorePage(Page<EduClassStudentScoreVO> page,
                                                      Long classId,
                                                      Long levelId,
                                                      String userName) {
        return scoreMapper.selectScorePage(page, classId, levelId, userName);
    }

    @Override
    public boolean mergeLevelScores(Long classId, Long levelId, List<Long> userIds, String mergeType) {
        String operator = SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system");
        LocalDateTime now = LocalDateTime.now();
        int processed = 0;
        for (Long userId : userIds) {
            // 校验该用户是否属于该班级
            int inClass = classStudentMapper.checkUserInClass(classId, userId);
            if (inClass == 0) {
                throw new RuntimeException("用户不属于该班级: " + userId);
            }

            ScoreAggregationResult agg = scoreMapper.aggregateUserLevel(userId, levelId);
            if (agg == null || agg.getSubmitCount() == null || agg.getSubmitCount() == 0) {
                // 没有提交记录，跳过或置0
                upsertScore(classId, userId, levelId, 0, 0.0, 0, 0, null, operator, now);
                processed++;
                continue;
            }
            int finalScore = 0;
            switch (mergeType == null ? "MAX" : mergeType.toUpperCase()) {
                case "AVG":
                    finalScore = (int)Math.round(agg.getAvgScore() != null ? agg.getAvgScore() : 0);
                    break;
                case "LATEST":
                    ProgramSubmission latest = submissionMapper.selectLatestSubmission(userId, levelId);
                    finalScore = latest != null && latest.getScore() != null ? latest.getScore() : 0;
                    break;
                case "MAX":
                default:
                    finalScore = agg.getBestScore() != null ? agg.getBestScore() : 0;
                    break;
            }
            upsertScore(classId, userId, levelId,
                    agg.getBestScore() != null ? agg.getBestScore() : 0,
                    agg.getAvgScore() != null ? agg.getAvgScore() : 0.0,
                    agg.getSubmitCount() != null ? agg.getSubmitCount() : 0,
                    finalScore,
                    agg.getLastSubmitTime(),
                    operator,
                    now);
            processed++;
        }
        return processed == userIds.size();
    }

    private void upsertScore(Long classId, Long userId, Long levelId,
                             Integer bestScore, Double avgScore, Integer submitCount,
                             Integer finalScore, LocalDateTime lastSubmitTime,
                             String operator, LocalDateTime now) {
        // 先尝试更新
        LambdaUpdateWrapper<EduClassStudentScore> update = new LambdaUpdateWrapper<>();
        update.eq(EduClassStudentScore::getClassId, classId)
                .eq(EduClassStudentScore::getUserId, userId)
                .eq(EduClassStudentScore::getLevelId, levelId)
                .set(EduClassStudentScore::getBestScore, bestScore)
                .set(EduClassStudentScore::getAvgScore, avgScore)
                .set(EduClassStudentScore::getSubmitCount, submitCount)
                .set(EduClassStudentScore::getFinalScore, finalScore)
                .set(EduClassStudentScore::getLastSubmitTime, lastSubmitTime)
                .set(EduClassStudentScore::getLastUpdateTime, now);
        boolean updated = update(update);
        if (!updated) {
            EduClassStudentScore s = new EduClassStudentScore();
            s.setClassId(classId);
            s.setUserId(userId);
            s.setLevelId(levelId);
            s.setBestScore(bestScore);
            s.setAvgScore(avgScore);
            s.setSubmitCount(submitCount);
            s.setFinalScore(finalScore);
            s.setLastSubmitTime(lastSubmitTime);
            s.setCreateTime(now);
            s.setLastUpdateTime(now);
            save(s);
        }
    }
}
