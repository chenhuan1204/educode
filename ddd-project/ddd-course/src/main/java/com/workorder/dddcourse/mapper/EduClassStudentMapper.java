package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddframework.domain.entity.SysUser;
import com.workorder.dddcourse.domain.entity.EduClassStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EduClassStudentMapper extends BaseMapper<EduClassStudent> {

    /**
     * 查询班级下的学生用户列表
     */
    IPage<SysUser> selectStudentsByClass(Page<SysUser> page,
                                         @Param("classId") Long classId,
                                         @Param("userName") String userName);

    /**
     * 查询候选学生（角色为student，且未加入同一课程的任何班级）
     */
    IPage<SysUser> selectCandidateStudentsByCourse(Page<SysUser> page,
                                                   @Param("courseId") Long courseId,
                                                   @Param("userName") String userName);

    /**
     * 校验学生是否已在同一课程中任一班级
     */
    int checkStudentExistsInCourse(@Param("courseId") Long courseId,
                                   @Param("userId") Long userId);

    /**
     * 校验用户是否拥有学生角色
     */
    int checkUserHasStudentRole(@Param("userId") Long userId,
                                @Param("roleCode") String roleCode);

    /**
     * 批量添加学生到班级
     */
    int batchInsertClassStudents(@Param("classId") Long classId,
                                 @Param("courseId") Long courseId,
                                 @Param("userIds") List<Long> userIds,
                                 @Param("operator") String operator);

    /**
     * 批量从班级移除学生
     */
    int batchDeleteClassStudents(@Param("classId") Long classId,
                                 @Param("userIds") List<Long> userIds);

    /**
     * 校验用户是否在指定班级
     */
    int checkUserInClass(@Param("classId") Long classId,
                         @Param("userId") Long userId);
}
