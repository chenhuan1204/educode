package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddcourse.domain.entity.ProgramTestCase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 测试用例Mapper接口
 */
@Mapper
public interface ProgramTestCaseMapper extends BaseMapper<ProgramTestCase> {

    /**
     * 查询关卡的所有测试用例
     */
    List<ProgramTestCase> selectByLevelId(@Param("levelId") Long levelId);

    /**
     * 查询关卡的示例测试用例
     */
    List<ProgramTestCase> selectSamplesByLevelId(@Param("levelId") Long levelId);
}
