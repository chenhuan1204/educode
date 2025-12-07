package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.vo.EduClassStudentScoreVO;

import java.util.List;

public interface EduClassStudentScoreService {
    IPage<EduClassStudentScoreVO> getScorePage(Page<EduClassStudentScoreVO> page,
                                               Long classId,
                                               Long levelId,
                                               String userName);

    /**
     * 合并关卡成绩为最终成绩
     * mergeType: MAX, AVG, LATEST
     */
    boolean mergeLevelScores(Long classId, Long levelId, List<Long> userIds, String mergeType);
}
