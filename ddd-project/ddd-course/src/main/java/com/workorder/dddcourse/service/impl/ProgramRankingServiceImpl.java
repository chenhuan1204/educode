package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.domain.entity.ProgramRanking;
import com.workorder.dddcourse.mapper.ProgramRankingMapper;
import com.workorder.dddcourse.service.ProgramRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 排行榜Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramRankingServiceImpl extends ServiceImpl<ProgramRankingMapper, ProgramRanking>
        implements ProgramRankingService {

    private final ProgramRankingMapper rankingMapper;

    @Override
    public IPage<ProgramRanking> getRankingPage(Page<ProgramRanking> page, String username) {
        return rankingMapper.selectRankingPage(page, username);
    }

    @Override
    public List<ProgramRanking> getTopRankings(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return rankingMapper.selectTopRankings(limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshRanking() {
        try {
            rankingMapper.refreshRanking();
            log.info("排行榜刷新成功");
        } catch (Exception e) {
            log.error("排行榜刷新失败", e);
            throw new RuntimeException("排行榜刷新失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRanking(Long userId) {
        try {
            rankingMapper.updateUserRanking(userId);
        } catch (Exception e) {
            log.error("更新用户排行榜失败: userId={}", userId, e);
        }
    }
}
