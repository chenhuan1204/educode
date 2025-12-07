package com.workorder.dddframework.security.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddframework.domain.entity.SysRole;

import java.util.List;

public interface ISysRoleService extends IService<SysRole> {

    /**
     * 新增角色
     */
    boolean saveRole(SysRole role);

    /**
     * 根据用户ID获取角色列表
     */
    List<SysRole> getRolesByUserId(String userId);
}