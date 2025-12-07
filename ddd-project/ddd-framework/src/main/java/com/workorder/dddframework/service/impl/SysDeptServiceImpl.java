package com.workorder.dddframework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddframework.mapper.SysDeptMapper;
import com.workorder.dddframework.service.SysDeptService;
import com.workorder.dddframework.domain.entity.SysDept;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept>
        implements SysDeptService {

    @Override
    public List<SysDept> getDeptTree(String deptName, Integer status) {
        List<SysDept> depts = baseMapper.selectDeptTree(deptName, status);
        return buildDeptTree(depts);
    }

    @Override
    public boolean saveDept(SysDept dept) {
        // 检查部门名称唯一性
        if (!checkDeptNameUnique(dept)) {
            throw new RuntimeException("部门名称已存在");
        }

        // 设置祖级列表
        if (dept.getParentId() == null || dept.getParentId() == 0) {
            dept.setAncestors("0");
        } else {
            SysDept parentDept = getById(dept.getParentId());
            if (parentDept == null) {
                throw new RuntimeException("父部门不存在");
            }
            dept.setAncestors(parentDept.getAncestors() + "," + dept.getParentId());
        }

        return save(dept);
    }

    @Override
    public boolean updateDept(SysDept dept) {
        // 检查部门名称唯一性
        if (!checkDeptNameUnique(dept)) {
            throw new RuntimeException("部门名称已存在");
        }

        // 如果父部门发生变化，更新祖级列表
        SysDept oldDept = getById(dept.getId());
        if (oldDept != null && !oldDept.getParentId().equals(dept.getParentId())) {
            SysDept parentDept = getById(dept.getParentId());
            if (parentDept != null) {
                dept.setAncestors(parentDept.getAncestors() + "," + dept.getParentId());
            }

            // 更新子部门的祖级列表
            updateDeptChildren(dept.getId(), dept.getAncestors());
        }

        return updateById(dept);
    }

    @Override
    public boolean deleteDept(Long deptId) {
        // 检查是否存在子部门
        int childCount = (int) count(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, deptId)
                .eq(SysDept::getDelFlag, 0));
        if (childCount > 0) {
            throw new RuntimeException("存在子部门，无法删除");
        }

        // 检查部门下是否有用户
        // 这里需要注入UserMapper来检查

        return removeById(deptId);
    }

    @Override
    public boolean checkDeptNameUnique(SysDept dept) {
        Long deptId = dept.getId() == null ? -1L : dept.getId();
        SysDept info = getOne(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getName, dept.getName())
                .eq(SysDept::getParentId, dept.getParentId())
                .eq(SysDept::getDelFlag, 0)
                .last("LIMIT 1"));
        return info == null || info.getId().equals(deptId);
    }

    @Override
    public SysDept getDeptById(Long deptId) {
        return getById(deptId);
    }

    /**
     * 构建部门树
     */
    private List<SysDept> buildDeptTree(List<SysDept> depts) {
        List<SysDept> returnList = new ArrayList<>();
        List<Long> tempList = depts.stream().map(SysDept::getId).collect(Collectors.toList());

        for (SysDept dept : depts) {
            // 如果是顶级节点
            if (!tempList.contains(dept.getParentId())) {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }

        if (returnList.isEmpty()) {
            returnList = depts;
        }
        return returnList;
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<SysDept> list, SysDept t) {
        List<SysDept> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysDept tChild : childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<SysDept> getChildList(List<SysDept> list, SysDept t) {
        return list.stream()
                .filter(n -> n.getParentId() != null && n.getParentId().equals(t.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<SysDept> list, SysDept t) {
        return getChildList(list, t).size() > 0;
    }

    /**
     * 更新子部门祖级列表
     */
    private void updateDeptChildren(Long deptId, String ancestors) {
        List<SysDept> children = baseMapper.selectByParentId(deptId);
        for (SysDept child : children) {
            child.setAncestors(ancestors + "," + deptId);
            updateDeptChildren(child.getId(), child.getAncestors());
        }
        if (!children.isEmpty()) {
            updateBatchById(children);
        }
    }
}