package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.workorder.dddcourse.domain.entity.EduCourse;
import com.workorder.dddcourse.mapper.EduCourseMapper;
import com.workorder.dddcourse.service.EduCourseService;
import com.workorder.dddframework.security.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EduCourseServiceImpl extends ServiceImpl<EduCourseMapper, EduCourse>
        implements EduCourseService {

    private final EduCourseMapper eduCourseMapper;

    @Override
    public IPage<EduCourse> getCoursePage(Page<EduCourse> page, String courseName,
                                          Long deptId, String courseType, Integer status) {
        return eduCourseMapper.selectCoursePage(page, courseName, deptId, courseType, status);
    }

    @Override
    public EduCourse getCourseWithDeptById(Long courseId) {
        return eduCourseMapper.selectCourseWithDeptById(courseId);
    }

    @Override
    public boolean saveCourse(EduCourse course) {
        // 验证必填字段
        if (course.getName() == null || course.getName().trim().isEmpty()) {
            throw new RuntimeException("课程名称不能为空");
        }
        
        // 检查课程编码唯一性
        if (!checkCourseCodeUnique(course)) {
            throw new RuntimeException("课程编码已存在");
        }

        // 设置创建信息
        course.setCreateBy(SecurityUtils.getCurrentUser()
                .map(user -> user.getUsername())
                .orElse("system"));
        course.setCreateTime(LocalDateTime.now());
        course.setLastUpdateBy(course.getCreateBy());
        course.setLastUpdateTime(LocalDateTime.now());

        return save(course);
    }

    @Override
    public boolean updateCourse(EduCourse course) {
        // 验证必填字段
        if (course.getName() == null || course.getName().trim().isEmpty()) {
            throw new RuntimeException("课程名称不能为空");
        }
        
        // 检查课程编码唯一性
        if (!checkCourseCodeUnique(course)) {
            throw new RuntimeException("课程编码已存在");
        }

        // 设置更新信息
        course.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(user -> user.getUsername())
                .orElse("system"));
        course.setLastUpdateTime(LocalDateTime.now());

        return updateById(course);
    }

    @Override
    public boolean deleteCourse(Long courseId) {
        // 先检查课程是否存在
        if (getById(courseId) == null) {
            throw new RuntimeException("课程不存在");
        }

        // 使用 LambdaUpdateWrapper 直接更新，避免 @TableLogic 的影响
        LambdaUpdateWrapper<EduCourse> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(EduCourse::getDelFlag, 1)
                .set(EduCourse::getLastUpdateTime, LocalDateTime.now())
                .set(EduCourse::getLastUpdateBy, SecurityUtils.getCurrentUser()
                        .map(user -> user.getUsername())
                        .orElse("system"))
                .eq(EduCourse::getId, courseId);
        return update(updateWrapper);
    }


    @Override
    public boolean deleteCourses(List<Long> courseIds) {
        LambdaUpdateWrapper<EduCourse> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(EduCourse::getDelFlag, 1)
                .set(EduCourse::getLastUpdateTime, LocalDateTime.now())
                .set(EduCourse::getLastUpdateBy, SecurityUtils.getCurrentUser()
                        .map(user -> user.getUsername())
                        .orElse("system"))
                .in(EduCourse::getId, courseIds);
        return update(updateWrapper);
    }

    @Override
    public boolean checkCourseCodeUnique(EduCourse course) {
        Long courseId = course.getId() == null ? -1L : course.getId();
        int count = eduCourseMapper.checkCourseCodeUnique(course.getCode(), courseId);
        return count == 0;
    }

    @Override
    public boolean deactivateCourse(Long courseId) {
        EduCourse course = getById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        course.setStatus(0);
        course.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(user -> user.getUsername())
                .orElse("system"));
        course.setLastUpdateTime(LocalDateTime.now());

        return updateById(course);
    }

    @Override
    public boolean activateCourse(Long courseId) {
        EduCourse course = getById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        course.setStatus(1);
        course.setLastUpdateBy(SecurityUtils.getCurrentUser()
                .map(user -> user.getUsername())
                .orElse("system"));
        course.setLastUpdateTime(LocalDateTime.now());

        return updateById(course);
    }
}