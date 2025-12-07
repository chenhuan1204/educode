package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.ProgramLevel;
import com.workorder.dddcourse.domain.vo.ProgramLevelDetailVO;

import java.util.List;

/**
 * 关卡Service接口
 */
public interface ProgramLevelService extends IService<ProgramLevel> {

    /**
     * 分页查询关卡列表
     */
    IPage<ProgramLevel> getLevelPage(Page<ProgramLevel> page, String language,
                                     Integer difficulty, String category, Integer status);

    /**
     * 查询关卡详情(包含用户进度)
     */
    ProgramLevelDetailVO getLevelDetailWithProgress(Long levelId, Long userId);

    /**
     * 根据语言查询所有启用的关卡
     */
    List<ProgramLevel> getEnabledLevelsByLanguage(String language);

    /**
     * 创建关卡
     */
    boolean createLevel(ProgramLevel level);

    /**
     * 更新关卡
     */
    boolean updateLevel(ProgramLevel level);

    /**
     * 删除关卡
     */
    boolean deleteLevel(Long levelId);

    /**
     * 启用/禁用关卡
     */
    boolean updateLevelStatus(Long levelId, Integer status);

    /**
     * 更新通过人数和提交人数
     */
    void updateLevelStatistics(Long levelId);

    /**
     * 检查关卡编码是否唯一
     */
    boolean checkLevelCodeUnique(String levelCode, Long levelId);
}
