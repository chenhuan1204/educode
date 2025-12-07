package com.workorder.dddframework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddframework.domain.entity.SysDept;

import java.util.List;

public interface SysDeptService extends IService<SysDept> {

    /**
     * 查询部门树
     */
    List<SysDept> getDeptTree(String deptName, Integer status);

    /**
     * 新增部门
     */
    boolean saveDept(SysDept dept);

    /**
     * 更新部门
     */
    boolean updateDept(SysDept dept);

    /**
     * 删除部门
     */
    boolean deleteDept(Long deptId);

    /**
     * 检查部门名称是否唯一
     */
    boolean checkDeptNameUnique(SysDept dept);

    /**
     * 根据ID查询部门信息
     */
    SysDept getDeptById(Long deptId);
}