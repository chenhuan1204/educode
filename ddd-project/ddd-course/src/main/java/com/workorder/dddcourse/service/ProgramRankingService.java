package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.ProgramRanking;

import java.util.List;

/**
 * 排行榜Service接口
 */
public interface ProgramRankingService extends IService<ProgramRanking> {

    /**
     * 分页查询排行榜
     */
    IPage<ProgramRanking> getRankingPage(Page<ProgramRanking> page, String username);

    /**
     * 查询Top N排行榜
     */
    List<ProgramRanking> getTopRankings(Integer limit);

    /**
     * 刷新排行榜(重新计算所有用户的积分和排名)
     */
    void refreshRanking();

    /**
     * 更新用户排行榜数据
     */
    void updateUserRanking(Long userId);
}
