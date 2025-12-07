package com.workorder.dddframework.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.domain.entity.SysRole;
import com.workorder.dddframework.security.service.ISysRoleService;
import com.workorder.dddframework.security.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@Slf4j
public class SysRoleController {

    @Autowired
    private ISysRoleService sysRoleService;

    /**
     * 新增角色
     */
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('system:role:add')")
    public Result<?> save(@RequestBody @Valid SysRole role) {
        try {
            boolean success = sysRoleService.saveRole(role);
            if (success) {
                return Result.success("角色新增成功");
            } else {
                return Result.error("角色新增失败");
            }
        } catch (Exception e) {
            log.error("新增角色失败: {}", e.getMessage());
            return Result.error("新增角色失败");
        }
    }

    /**
     * 角色列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:role:list')")
    public Result<?> list(SysRoleQueryFrom role) {
        Page<SysRole> page = new Page<>(role.getPageNum(), role.getPageSize());
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getDelFlag, 0);
        queryWrapper.like(StringUtils.isNotBlank(role.getName()), SysRole::getName, role.getName());
        queryWrapper.orderByDesc(SysRole::getCreateTime);

        Page<SysRole> rolePage = sysRoleService.page(page, queryWrapper);
        return Result.success(rolePage);
    }

    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<?> getById(@PathVariable String id) {
        SysRole role = sysRoleService.getById(id);
        if (role == null || role.getDelFlag() == -1) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    /**
     * 更新角色
     */
    @PutMapping("/update")
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<?> update(@RequestBody @Valid SysRole role) {
        String username = SecurityUtils.getCurrentUsername().get();
        role.setLastUpdateBy(username);

        boolean success = sysRoleService.updateById(role);
        if (success) {
            return Result.success("角色更新成功");
        } else {
            return Result.error("角色更新失败");
        }
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:remove')")
    public Result<?> delete(@PathVariable String id) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setDelFlag(-1);
        role.setLastUpdateBy(SecurityUtils.getCurrentUsername().get());

        boolean success = sysRoleService.updateById(role);
        if (success) {
            return Result.success("角色删除成功");
        } else {
            return Result.error("角色删除失败");
        }
    }
    @Data
    public static class SysRoleQueryFrom {
        private String name;
        private String delFlag;
        private Integer pageNum = 1;
        private Integer pageSize = 10;
    }
}