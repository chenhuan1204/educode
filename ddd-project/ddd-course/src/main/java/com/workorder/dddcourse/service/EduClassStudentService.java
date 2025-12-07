package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddframework.domain.entity.SysUser;

import java.util.List;

public interface EduClassStudentService {

    IPage<SysUser> getClassStudents(Page<SysUser> page, Long classId, String userName);

    IPage<SysUser> getCandidateStudents(Page<SysUser> page, Long classId, String userName);

    boolean addStudents(Long classId, List<Long> userIds);

    boolean removeStudents(Long classId, List<Long> userIds);
}
