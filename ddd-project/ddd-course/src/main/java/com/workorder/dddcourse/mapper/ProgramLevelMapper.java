package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.ProgramLevel;
import com.workorder.dddcourse.domain.vo.ProgramLevelDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 关卡Mapper接口
 */
@Mapper
public interface ProgramLevelMapper extends BaseMapper<ProgramLevel> {

    /**
     * 分页查询关卡列表
     */
    IPage<ProgramLevel> selectLevelPage(Page<ProgramLevel> page,
                                        @Param("language") String language,
                                        @Param("difficulty") Integer difficulty,
                                        @Param("category") String category,
                                        @Param("status") Integer status);

    /**
     * 查询关卡详情(包含用户进度)
     */
    ProgramLevelDetailVO selectLevelDetailWithProgress(@Param("levelId") Long levelId,
                                                        @Param("userId") Long userId);

    /**
     * 根据语言查询所有启用的关卡
     */
    List<ProgramLevel> selectEnabledLevelsByLanguage(@Param("language") String language);

    /**
     * 更新通过人数和提交人数
     */
    int updateLevelStatistics(@Param("levelId") Long levelId);
}
