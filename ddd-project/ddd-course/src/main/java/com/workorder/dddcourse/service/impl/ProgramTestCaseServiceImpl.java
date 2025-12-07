package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.domain.entity.ProgramTestCase;
import com.workorder.dddcourse.mapper.ProgramTestCaseMapper;
import com.workorder.dddcourse.service.ProgramTestCaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 测试用例Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramTestCaseServiceImpl extends ServiceImpl<ProgramTestCaseMapper, ProgramTestCase>
        implements ProgramTestCaseService {

    private final ProgramTestCaseMapper testCaseMapper;

    @Override
    public List<ProgramTestCase> getTestCasesByLevelId(Long levelId) {
        return testCaseMapper.selectByLevelId(levelId);
    }

    @Override
    public List<ProgramTestCase> getSamplesByLevelId(Long levelId) {
        return testCaseMapper.selectSamplesByLevelId(levelId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCreateTestCases(List<ProgramTestCase> testCases) {
        if (testCases == null || testCases.isEmpty()) {
            return true;
        }
        
        LocalDateTime now = LocalDateTime.now();
        for (ProgramTestCase testCase : testCases) {
            testCase.setCreateTime(now);
            testCase.setLastUpdateTime(now);
            if (testCase.getStatus() == null) {
                testCase.setStatus(1); // 默认启用
            }
        }
        
        return saveBatch(testCases);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByLevelId(Long levelId) {
        LambdaQueryWrapper<ProgramTestCase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProgramTestCase::getLevelId, levelId);
        return remove(wrapper);
    }
}
