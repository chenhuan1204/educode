package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.EduClass;

import java.util.List;

public interface EduClassService extends IService<EduClass> {

    /**
     * 分页查询班级列表
     */
    IPage<EduClass> getClassPage(Page<EduClass> page, String className,
                                 Long courseId, String teacher, Integer status);

    /**
     * 根据ID获取班级详情
     */
    EduClass getClassWithCourseById(Long classId);

    /**
     * 新增班级
     */
    boolean saveClass(EduClass clazz);

    /**
     * 更新班级
     */
    boolean updateClass(EduClass clazz);

    /**
     * 删除班级
     */
    boolean deleteClass(Long classId);

    /**
     * 批量删除班级
     */
    boolean deleteClasses(List<Long> classIds);

    /**
     * 检查班级编码是否唯一
     */
    boolean checkClassCodeUnique(EduClass clazz);

    /**
     * 停用班级
     */
    boolean deactivateClass(Long classId);

    /**
     * 启用班级
     */
    boolean activateClass(Long classId);
}
