package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.EduClass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EduClassMapper extends BaseMapper<EduClass> {

    /**
     * 分页查询班级列表（包含课程信息）
     */
    IPage<EduClass> selectClassPage(Page<EduClass> page,
                                    @Param("className") String className,
                                    @Param("courseId") Long courseId,
                                    @Param("teacher") String teacher,
                                    @Param("status") Integer status);

    /**
     * 根据ID查询班级详情（包含课程信息）
     */
    EduClass selectClassWithCourseById(@Param("classId") Long classId);

    /**
     * 检查班级编码是否唯一
     */
    int checkClassCodeUnique(@Param("code") String code,
                             @Param("classId") Long classId);
}
