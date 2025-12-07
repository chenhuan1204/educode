package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.EduClass;
import com.workorder.dddcourse.service.EduClassService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/edu/classes")
@RequiredArgsConstructor
@Slf4j
public class EduClassController {

    private final EduClassService classService;

    /**
     * 分页查询班级列表
     */
    @GetMapping("/page")
    @Log(module = "课程班级管理", content = "分页查询班级列表", saveResponse = false)
    public Result<IPage<EduClass>> getClassPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String teacher,
            @RequestParam(required = false) Integer status) {

        try {
            Page<EduClass> page = new Page<>(pageNum, pageSize);
            IPage<EduClass> result = classService.getClassPage(page, className, courseId, teacher, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询班级列表失败", e);
            return Result.error("查询班级列表失败");
        }
    }

    /**
     * 查询班级详情
     */
    @GetMapping("/{classId}")
    @Log(module = "课程班级管理", content = "查询班级详情", saveResponse = false)
    public Result<EduClass> getClassDetail(@PathVariable Long classId) {
        try {
            EduClass clazz = classService.getClassWithCourseById(classId);
            if (clazz == null) {
                return Result.error("班级不存在");
            }
            return Result.success(clazz);
        } catch (Exception e) {
            log.error("查询班级详情失败", e);
            return Result.error("查询班级详情失败");
        }
    }

    /**
     * 新增班级
     */
    @PostMapping
    @Log(module = "课程班级管理", content = "新增班级", saveRequest = true, saveResponse = true)
    public Result<Boolean> createClass(@Valid @RequestBody EduClass clazz) {
        try {
            boolean result = classService.saveClass(clazz);
            return result ? Result.success(true) : Result.error("新增班级失败");
        } catch (RuntimeException e) {
            log.error("新增班级失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新班级
     */
    @PutMapping
    @Log(module = "课程班级管理", content = "更新班级", saveRequest = true, saveResponse = true)
    public Result<Boolean> updateClass(@Valid @RequestBody EduClass clazz) {
        try {
            boolean result = classService.updateClass(clazz);
            return result ? Result.success(true) : Result.error("更新班级失败");
        } catch (RuntimeException e) {
            log.error("更新班级失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/{classId}")
    @Log(module = "课程班级管理", content = "删除班级")
    public Result<Boolean> deleteClass(@PathVariable Long classId) {
        try {
            boolean result = classService.deleteClass(classId);
            return result ? Result.success(true) : Result.error("删除班级失败");
        } catch (RuntimeException e) {
            log.error("删除班级失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除班级
     */
    @PostMapping("/batch-delete")
    @Log(module = "课程班级管理", content = "批量删除班级")
    public Result<Boolean> batchDeleteClasses(@RequestBody List<Long> classIds) {
        try {
            boolean result = classService.deleteClasses(classIds);
            return result ? Result.success(true) : Result.error("批量删除班级失败");
        } catch (RuntimeException e) {
            log.error("批量删除班级失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 停用班级
     */
    @PostMapping("/{classId}/deactivate")
    @Log(module = "课程班级管理", content = "停用班级", saveRequest = true, saveResponse = true)
    public Result<Boolean> deactivateClass(@PathVariable Long classId) {
        try {
            boolean result = classService.deactivateClass(classId);
            return result ? Result.success(true) : Result.error("停用班级失败");
        } catch (RuntimeException e) {
            log.error("停用班级失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 启用班级
     */
    @PostMapping("/{classId}/activate")
    @Log(module = "课程班级管理", content = "启用班级", saveRequest = true, saveResponse = true)
    public Result<Boolean> activateClass(@PathVariable Long classId) {
        try {
            boolean result = classService.activateClass(classId);
            return result ? Result.success(true) : Result.error("启用班级失败");
        } catch (RuntimeException e) {
            log.error("启用班级失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查班级编码是否唯一
     */
    @GetMapping("/checkCodeUnique")
    @Log(module = "课程班级管理", content = "检查班级编码唯一性", saveResponse = false)
    public Result<Boolean> checkCodeUnique(@RequestParam String code,
                                           @RequestParam(required = false) Long classId) {
        try {
            EduClass clazz = new EduClass();
            clazz.setId(classId);
            clazz.setCode(code);
            boolean isUnique = classService.checkClassCodeUnique(clazz);
            return Result.success(isUnique);
        } catch (Exception e) {
            log.error("检查班级编码失败", e);
            return Result.error("检查班级编码失败");
        }
    }
}
