package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.domain.entity.ProgramProgress;
import com.workorder.dddcourse.mapper.ProgramProgressMapper;
import com.workorder.dddcourse.service.ProgramProgressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户进度Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramProgressServiceImpl extends ServiceImpl<ProgramProgressMapper, ProgramProgress>
        implements ProgramProgressService {

    private final ProgramProgressMapper progressMapper;

    @Override
    public ProgramProgress getUserProgress(Long userId, Long levelId) {
        return progressMapper.selectByUserAndLevel(userId, levelId);
    }

    @Override
    public List<ProgramProgress> getUserAllProgress(Long userId) {
        return progressMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long userId, String username, Long levelId,
                              Integer score, Integer status) {
        // 查询现有进度
        ProgramProgress progress = getUserProgress(userId, levelId);
        
        if (progress == null) {
            // 创建新进度
            progress = new ProgramProgress();
            progress.setUserId(userId);
            progress.setUsername(username);
            progress.setLevelId(levelId);
            progress.setIsPassed(status == 2 ? 1 : 0);
            progress.setBestScore(score);
            progress.setSubmitCount(1);
            progress.setLastSubmitTime(LocalDateTime.now());
            progress.setCreateTime(LocalDateTime.now());
            progress.setLastUpdateTime(LocalDateTime.now());
            
            if (status == 2) {
                progress.setPassTime(LocalDateTime.now());
            }
            
            save(progress);
        } else {
            // 更新现有进度
            progress.setSubmitCount(progress.getSubmitCount() + 1);
            progress.setLastSubmitTime(LocalDateTime.now());
            progress.setLastUpdateTime(LocalDateTime.now());
            
            // 更新最高分数
            if (score > progress.getBestScore()) {
                progress.setBestScore(score);
            }
            
            // 更新通过状态
            if (status == 2 && progress.getIsPassed() == 0) {
                progress.setIsPassed(1);
                progress.setPassTime(LocalDateTime.now());
            }
            
            updateById(progress);
        }
    }

    @Override
    public Map<String, Object> getUserStatistics(Long userId) {
        List<ProgramProgress> progressList = getUserAllProgress(userId);
        
        Map<String, Object> statistics = new HashMap<>();
        
        int totalLevels = progressList.size();
        int passedLevels = (int) progressList.stream()
            .filter(p -> p.getIsPassed() == 1)
            .count();
        int totalScore = progressList.stream()
            .mapToInt(ProgramProgress::getBestScore)
            .sum();
        int totalSubmissions = progressList.stream()
            .mapToInt(ProgramProgress::getSubmitCount)
            .sum();
        
        double passRate = totalLevels > 0 ? 
            (double) passedLevels * 100 / totalLevels : 0;
        
        statistics.put("totalLevels", totalLevels);
        statistics.put("passedLevels", passedLevels);
        statistics.put("totalScore", totalScore);
        statistics.put("totalSubmissions", totalSubmissions);
        statistics.put("passRate", Math.round(passRate * 100) / 100.0);
        
        return statistics;
    }
}
