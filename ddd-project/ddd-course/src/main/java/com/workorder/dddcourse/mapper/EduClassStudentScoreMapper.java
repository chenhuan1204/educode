package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddframework.domain.entity.SysUser;
import com.workorder.dddcourse.domain.entity.EduClassStudentScore;
import com.workorder.dddcourse.domain.vo.EduClassStudentScoreVO;
import com.workorder.dddcourse.domain.vo.ScoreAggregationResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EduClassStudentScoreMapper extends BaseMapper<EduClassStudentScore> {

    IPage<EduClassStudentScoreVO> selectScorePage(Page<EduClassStudentScoreVO> page,
                                                  @Param("classId") Long classId,
                                                  @Param("levelId") Long levelId,
                                                  @Param("userName") String userName);

    /** 统计某用户在某关卡的分数聚合 */
    ScoreAggregationResult aggregateUserLevel(@Param("userId") Long userId,
                                              @Param("levelId") Long levelId);
}
