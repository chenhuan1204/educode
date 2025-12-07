package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.ProgramProgress;

import java.util.List;

/**
 * 用户进度Service接口
 */
public interface ProgramProgressService extends IService<ProgramProgress> {

    /**
     * 查询用户进度
     */
    ProgramProgress getUserProgress(Long userId, Long levelId);

    /**
     * 查询用户的所有进度
     */
    List<ProgramProgress> getUserAllProgress(Long userId);

    /**
     * 更新用户进度
     */
    void updateProgress(Long userId, String username, Long levelId,
                       Integer score, Integer status);

    /**
     * 获取用户统计信息
     */
    java.util.Map<String, Object> getUserStatistics(Long userId);
}
