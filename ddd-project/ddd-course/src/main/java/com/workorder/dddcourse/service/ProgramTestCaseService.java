package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.ProgramTestCase;

import java.util.List;

/**
 * 测试用例Service接口
 */
public interface ProgramTestCaseService extends IService<ProgramTestCase> {

    /**
     * 查询关卡的所有测试用例
     */
    List<ProgramTestCase> getTestCasesByLevelId(Long levelId);

    /**
     * 查询关卡的示例测试用例
     */
    List<ProgramTestCase> getSamplesByLevelId(Long levelId);

    /**
     * 批量创建测试用例
     */
    boolean batchCreateTestCases(List<ProgramTestCase> testCases);

    /**
     * 删除关卡的所有测试用例
     */
    boolean deleteByLevelId(Long levelId);
}
