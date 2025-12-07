package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.domain.entity.ProgramLevel;
import com.workorder.dddcourse.domain.vo.ProgramLevelDetailVO;
import com.workorder.dddcourse.mapper.ProgramLevelMapper;
import com.workorder.dddcourse.service.ProgramLevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 关卡Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramLevelServiceImpl extends ServiceImpl<ProgramLevelMapper, ProgramLevel>
        implements ProgramLevelService {

    private final ProgramLevelMapper levelMapper;

    @Override
    public IPage<ProgramLevel> getLevelPage(Page<ProgramLevel> page, String language,
                                            Integer difficulty, String category, Integer status) {
        return levelMapper.selectLevelPage(page, language, difficulty, category, status);
    }

    @Override
    public ProgramLevelDetailVO getLevelDetailWithProgress(Long levelId, Long userId) {
        return levelMapper.selectLevelDetailWithProgress(levelId, userId);
    }

    @Override
    public List<ProgramLevel> getEnabledLevelsByLanguage(String language) {
        return levelMapper.selectEnabledLevelsByLanguage(language);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createLevel(ProgramLevel level) {
        // 检查编码唯一性
        if (!checkLevelCodeUnique(level.getLevelCode(), null)) {
            throw new RuntimeException("关卡编码已存在");
        }
        
        level.setCreateTime(LocalDateTime.now());
        level.setLastUpdateTime(LocalDateTime.now());
        
        // 设置默认值
        if (level.getStatus() == null) {
            level.setStatus(1); // 默认启用
        }
        if (level.getPassCount() == null) {
            level.setPassCount(0);
        }
        if (level.getSubmitCount() == null) {
            level.setSubmitCount(0);
        }
        
        return save(level);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateLevel(ProgramLevel level) {
        if (level.getId() == null) {
            throw new RuntimeException("关卡ID不能为空");
        }
        
        // 检查编码唯一性
        if (level.getLevelCode() != null &&
            !checkLevelCodeUnique(level.getLevelCode(), level.getId())) {
            throw new RuntimeException("关卡编码已存在");
        }
        
        level.setLastUpdateTime(LocalDateTime.now());
        return updateById(level);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteLevel(Long levelId) {
        if (levelId == null) {
            throw new RuntimeException("关卡ID不能为空");
        }
        return removeById(levelId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateLevelStatus(Long levelId, Integer status) {
        ProgramLevel level = new ProgramLevel();
        level.setId(levelId);
        level.setStatus(status);
        level.setLastUpdateTime(LocalDateTime.now());
        return updateById(level);
    }

    @Override
    public void updateLevelStatistics(Long levelId) {
        levelMapper.updateLevelStatistics(levelId);
    }

    @Override
    public boolean checkLevelCodeUnique(String levelCode, Long levelId) {
        LambdaQueryWrapper<ProgramLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProgramLevel::getLevelCode, levelCode);
        if (levelId != null) {
            wrapper.ne(ProgramLevel::getId, levelId);
        }
        return count(wrapper) == 0;
    }
}
