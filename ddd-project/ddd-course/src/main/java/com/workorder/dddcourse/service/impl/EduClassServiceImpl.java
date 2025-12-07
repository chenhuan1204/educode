package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.domain.entity.EduClass;
import com.workorder.dddcourse.mapper.EduClassMapper;
import com.workorder.dddcourse.service.EduClassService;
import com.workorder.dddframework.security.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class EduClassServiceImpl extends ServiceImpl<EduClassMapper, EduClass>
        implements EduClassService {

    private final EduClassMapper eduClassMapper;
    
    // 用于生成序列号的原子计数器
    private static final AtomicLong CODE_COUNTER = new AtomicLong(System.currentTimeMillis() % 100000);

    @Override
    public IPage<EduClass> getClassPage(Page<EduClass> page, String className,
                                        Long courseId, String teacher, Integer status) {
        return eduClassMapper.selectClassPage(page, className, courseId, teacher, status);
    }

    @Override
    public EduClass getClassWithCourseById(Long classId) {
        return eduClassMapper.selectClassWithCourseById(classId);
    }

    @Override
    public boolean saveClass(EduClass clazz) {
        // 必填校验
        if (clazz.getName() == null || clazz.getName().trim().isEmpty()) {
            throw new RuntimeException("班级名称不能为空");
        }
        if (clazz.getCourseId() == null) {
            throw new RuntimeException("课程ID不能为空");
        }

        // 自动生成班级编码
        if (clazz.getCode() == null || clazz.getCode().trim().isEmpty()) {
            clazz.setCode(generateClassCode(clazz.getCourseId()));
        }

        // 设置默认容量
        if (clazz.getCapacity() == null) {
            clazz.setCapacity(50); // 默认容量为50
        }

        // 编码唯一性校验
        if (!checkClassCodeUnique(clazz)) {
            throw new RuntimeException("班级编码已存在");
        }

        // 创建信息
        String operator = SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system");
        clazz.setCreateBy(operator);
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setLastUpdateBy(operator);
        clazz.setLastUpdateTime(LocalDateTime.now());

        return save(clazz);
    }

    @Override
    public boolean updateClass(EduClass clazz) {
        // 必填校验
        if (clazz.getName() == null || clazz.getName().trim().isEmpty()) {
            throw new RuntimeException("班级名称不能为空");
        }
        if (clazz.getCourseId() == null) {
            throw new RuntimeException("课程ID不能为空");
        }

        // 更新信息
        String operator = SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system");
        clazz.setLastUpdateBy(operator);
        clazz.setLastUpdateTime(LocalDateTime.now());

        return updateById(clazz);
    }

    @Override
    public boolean deleteClass(Long classId) {
        if (getById(classId) == null) {
            throw new RuntimeException("班级不存在");
        }
        LambdaUpdateWrapper<EduClass> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EduClass::getDelFlag, 1)
               .set(EduClass::getLastUpdateTime, LocalDateTime.now())
               .set(EduClass::getLastUpdateBy, SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system"))
               .eq(EduClass::getId, classId);
        return update(wrapper);
    }

    @Override
    public boolean deleteClasses(List<Long> classIds) {
        LambdaUpdateWrapper<EduClass> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EduClass::getDelFlag, 1)
               .set(EduClass::getLastUpdateTime, LocalDateTime.now())
               .set(EduClass::getLastUpdateBy, SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system"))
               .in(EduClass::getId, classIds);
        return update(wrapper);
    }

    @Override
    public boolean checkClassCodeUnique(EduClass clazz) {
        Long classId = clazz.getId() == null ? -1L : clazz.getId();
        int count = eduClassMapper.checkClassCodeUnique(clazz.getCode(), classId);
        return count == 0;
    }

    @Override
    public boolean deactivateClass(Long classId) {
        EduClass clazz = getById(classId);
        if (clazz == null) {
            throw new RuntimeException("班级不存在");
        }
        String operator = SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system");
        clazz.setStatus(0);
        clazz.setLastUpdateBy(operator);
        clazz.setLastUpdateTime(LocalDateTime.now());
        return updateById(clazz);
    }

    @Override
    public boolean activateClass(Long classId) {
        EduClass clazz = getById(classId);
        if (clazz == null) {
            throw new RuntimeException("班级不存在");
        }
        String operator = SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system");
        clazz.setStatus(1);
        clazz.setLastUpdateBy(operator);
        clazz.setLastUpdateTime(LocalDateTime.now());
        return updateById(clazz);
    }
    
    /**
     * 生成班级编码
     * 格式：C{课程ID}B{年月日}{序列号}
     * 例如：C1001B202312010001
     */
    private String generateClassCode(Long courseId) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long sequence = CODE_COUNTER.incrementAndGet() % 100000; // 保证序列号不超过5位数
        return String.format("C%dB%s%05d", courseId, dateStr, sequence);
    }
}