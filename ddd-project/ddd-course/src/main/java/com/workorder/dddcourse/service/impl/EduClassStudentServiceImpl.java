package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddframework.domain.entity.SysUser;
import com.workorder.dddframework.security.util.SecurityUtils;
import com.workorder.dddcourse.domain.entity.EduClass;
import com.workorder.dddcourse.mapper.EduClassMapper;
import com.workorder.dddcourse.mapper.EduClassStudentMapper;
import com.workorder.dddcourse.service.EduClassStudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EduClassStudentServiceImpl implements EduClassStudentService {

    private final EduClassMapper eduClassMapper;
    private final EduClassStudentMapper classStudentMapper;

    private static final String STUDENT_ROLE_CODE = "student";

    @Override
    public IPage<SysUser> getClassStudents(Page<SysUser> page, Long classId, String userName) {
        return classStudentMapper.selectStudentsByClass(page, classId, userName);
    }

    @Override
    public IPage<SysUser> getCandidateStudents(Page<SysUser> page, Long classId, String userName) {
        EduClass clazz = eduClassMapper.selectById(classId);
        if (clazz == null || clazz.getDelFlag() != null && clazz.getDelFlag() == 1) {
            throw new RuntimeException("班级不存在");
        }
        return classStudentMapper.selectCandidateStudentsByCourse(page, clazz.getCourseId(), userName);
    }

    @Override
    public boolean addStudents(Long classId, List<Long> userIds) {
        EduClass clazz = eduClassMapper.selectById(classId);
        if (clazz == null || clazz.getDelFlag() != null && clazz.getDelFlag() == 1) {
            throw new RuntimeException("班级不存在");
        }
        Long courseId = clazz.getCourseId();
        String operator = SecurityUtils.getCurrentUser().map(u -> u.getUsername()).orElse("system");

        for (Long userId : userIds) {
            // 校验学生角色
            int hasRole = classStudentMapper.checkUserHasStudentRole(userId, STUDENT_ROLE_CODE);
            if (hasRole == 0) {
                throw new RuntimeException("用户不是学生角色: " + userId);
            }
            // 校验同一课程内是否重复
            int exists = classStudentMapper.checkStudentExistsInCourse(courseId, userId);
            if (exists > 0) {
                throw new RuntimeException("同一课程内不可重复添加学生: " + userId);
            }
        }
        // 批量插入
        int inserted = classStudentMapper.batchInsertClassStudents(classId, courseId, userIds, operator);
        return inserted == userIds.size();
    }

    @Override
    public boolean removeStudents(Long classId, List<Long> userIds) {
        int updated = classStudentMapper.batchDeleteClassStudents(classId, userIds);
        return updated > 0;
    }
}
