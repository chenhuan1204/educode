package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.EduCourse;

import java.util.List;

public interface EduCourseService extends IService<EduCourse> {

    /**
     * 分页查询课程列表
     */
    IPage<EduCourse> getCoursePage(Page<EduCourse> page, String courseName,
                                   Long deptId, String courseType, Integer status);

    /**
     * 根据ID获取课程详情
     */
    EduCourse getCourseWithDeptById(Long courseId);

    /**
     * 新增课程
     */
    boolean saveCourse(EduCourse course);

    /**
     * 更新课程
     */
    boolean updateCourse(EduCourse course);

    /**
     * 删除课程
     */
    boolean deleteCourse(Long courseId);

    /**
     * 批量删除课程
     */
    boolean deleteCourses(List<Long> courseIds);

    /**
     * 检查课程编码是否唯一
     */
    boolean checkCourseCodeUnique(EduCourse course);

    /**
     * 停用课程
     */
    boolean deactivateCourse(Long courseId);

    /**
     * 启用课程
     */
    boolean activateCourse(Long courseId);
}