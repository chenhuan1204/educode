package com.workorder.dddframework.security.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddframework.domain.entity.SysRole;
import com.workorder.dddframework.mapper.SysRoleMapper;
import com.workorder.dddframework.mapper.SysUserRoleMapper;
import com.workorder.dddframework.security.service.ISysRoleService;
import com.workorder.dddframework.security.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveRole(SysRole role) {
        // 设置创建信息
        String username = SecurityUtils.getCurrentUsername().get();
        role.setCreateBy(username);
        role.setLastUpdateBy(username);
        role.setDelFlag(0);

        return this.save(role);
    }

    @Override
    public List<SysRole> getRolesByUserId(String userId) {
        return baseMapper.selectRolesByUserId(userId);
    }
}