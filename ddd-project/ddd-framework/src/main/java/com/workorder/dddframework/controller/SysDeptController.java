package com.workorder.dddframework.controller;

import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.domain.entity.SysDept;
import com.workorder.dddframework.service.SysDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/depts")
@Slf4j
public class SysDeptController {

    @Autowired
    private SysDeptService deptService;

    /**
     * 获取部门树
     */
    @GetMapping("/tree")
    public Result<List<SysDept>> getDeptTree(
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status) {
        try {
            List<SysDept> deptTree = deptService.getDeptTree(deptName, status);
            return Result.success(deptTree);
        } catch (Exception e) {
            log.error("获取部门树失败", e);
            return Result.error("获取部门树失败");
        }
    }

    /**
     * 新增部门
     */
    @PostMapping
    public Result<Boolean> addDept(@RequestBody SysDept dept) {
        try {
            boolean result = deptService.saveDept(dept);
            return result ? Result.success(true) : Result.error("新增部门失败");
        } catch (Exception e) {
            log.error("新增部门失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新部门
     */
    @PutMapping
    public Result<Boolean> updateDept(@RequestBody SysDept dept) {
        try {
            boolean result = deptService.updateDept(dept);
            return result ? Result.success(true) : Result.error("更新部门失败");
        } catch (Exception e) {
            log.error("更新部门失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除部门
     */
    @DeleteMapping("/{deptId}")
    public Result<Boolean> deleteDept(@PathVariable Long deptId) {
        try {
            boolean result = deptService.deleteDept(deptId);
            return result ? Result.success(true) : Result.error("删除部门失败");
        } catch (Exception e) {
            log.error("删除部门失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取部门详情
     */
    @GetMapping("/{deptId}")
    public Result<SysDept> getDeptById(@PathVariable Long deptId) {
        try {
            SysDept dept = deptService.getDeptById(deptId);
            return Result.success(dept);
        } catch (Exception e) {
            log.error("获取部门详情失败", e);
            return Result.error("获取部门详情失败");
        }
    }

    /**
     * 检查部门名称是否唯一
     */
    @GetMapping("/checkNameUnique")
    public Result<Boolean> checkNameUnique(@RequestParam String name,
                                           @RequestParam Long parentId,
                                           @RequestParam(required = false) Long deptId) {
        try {
            SysDept dept = new SysDept();
            dept.setId(deptId);
            dept.setName(name);
            dept.setParentId(parentId);
            boolean isUnique = deptService.checkDeptNameUnique(dept);
            return Result.success(isUnique);
        } catch (Exception e) {
            log.error("检查部门名称失败", e);
            return Result.error("检查部门名称失败");
        }
    }
}