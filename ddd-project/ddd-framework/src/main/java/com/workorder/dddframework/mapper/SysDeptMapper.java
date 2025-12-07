package com.workorder.dddframework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddframework.domain.entity.SysDept;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysDeptMapper extends BaseMapper<SysDept> {

    /**
     * 查询部门树结构
     */
    List<SysDept> selectDeptTree(@Param("deptName") String deptName,
                              @Param("status") Integer status);

    /**
     * 根据父ID查询子部门
     */
    @Select("SELECT * FROM sys_dept WHERE parent_id = #{parentId} AND del_flag = 0")
    List<SysDept> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 检查部门名称是否唯一
     */
    @Select("SELECT COUNT(*) FROM sys_dept WHERE name = #{name} AND parent_id = #{parentId} AND del_flag = 0")
    int checkDeptNameUnique(@Param("name") String name,
                            @Param("parentId") Long parentId);

    /**
     * 查询部门及子部门
     */
    @Select("SELECT * FROM sys_dept WHERE FIND_IN_SET(#{deptId}, ancestors) AND del_flag = 0")
    List<SysDept> selectDeptAndChildren(@Param("deptId") Long deptId);
}