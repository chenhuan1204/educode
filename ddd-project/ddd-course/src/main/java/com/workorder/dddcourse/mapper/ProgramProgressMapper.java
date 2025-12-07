package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddcourse.domain.entity.ProgramProgress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户进度Mapper接口
 */
@Mapper
public interface ProgramProgressMapper extends BaseMapper<ProgramProgress> {

    /**
     * 查询用户进度
     */
    ProgramProgress selectByUserAndLevel(@Param("userId") Long userId,
                                         @Param("levelId") Long levelId);

    /**
     * 查询用户的所有进度
     */
    List<ProgramProgress> selectByUserId(@Param("userId") Long userId);

    /**
     * 更新或插入用户进度
     */
    int upsertProgress(ProgramProgress progress);
}
