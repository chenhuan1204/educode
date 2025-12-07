package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.ProgramRanking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 排行榜Mapper接口
 */
@Mapper
public interface ProgramRankingMapper extends BaseMapper<ProgramRanking> {

    /**
     * 分页查询排行榜
     */
    IPage<ProgramRanking> selectRankingPage(Page<ProgramRanking> page,
                                            @Param("username") String username);

    /**
     * 查询Top N排行榜
     */
    List<ProgramRanking> selectTopRankings(@Param("limit") Integer limit);

    /**
     * 刷新排行榜(重新计算所有用户的积分和排名)
     */
    int refreshRanking();

    /**
     * 更新用户排行榜数据
     */
    int updateUserRanking(@Param("userId") Long userId);
}
