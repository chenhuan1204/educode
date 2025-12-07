package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.EduCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EduCourseMapper extends BaseMapper<EduCourse> {

    /**
     * 分页查询课程列表（包含部门信息）
     */
    IPage<EduCourse> selectCoursePage(Page<EduCourse> page,
                                      @Param("courseName") String courseName,
                                      @Param("deptId") Long deptId,
                                      @Param("courseType") String courseType,
                                      @Param("status") Integer status);

    /**
     * 根据ID查询课程详情（包含部门信息）
     */
    EduCourse selectCourseWithDeptById(@Param("courseId") Long courseId);

    /**
     * 检查课程编码是否唯一
     */
    int checkCourseCodeUnique(@Param("code") String code,
                              @Param("courseId") Long courseId);
}