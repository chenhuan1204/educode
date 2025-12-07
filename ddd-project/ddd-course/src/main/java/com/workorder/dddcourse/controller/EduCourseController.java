package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.EduCourse;
import com.workorder.dddcourse.service.EduCourseService;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/edu/courses")
@RequiredArgsConstructor
@Slf4j
public class EduCourseController {

    private final EduCourseService courseService;

    /**
     * 分页查询课程列表
     */
    @GetMapping("/page")
    @Log(module = "课程管理", content = "分页查询课程列表", saveResponse = false)
    public Result<IPage<EduCourse>> getCoursePage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String courseType,
            @RequestParam(required = false) Integer status) {

        try {
            Page<EduCourse> page = new Page<>(pageNum, pageSize);
            IPage<EduCourse> result = courseService.getCoursePage(page, courseName, deptId, courseType, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询课程列表失败", e);
            return Result.error("查询课程列表失败");
        }
    }

    /**
     * 查询课程详情
     */
    @GetMapping("/{courseId}")
    @Log(module = "课程管理", content = "查询课程详情", saveResponse = false)
    public Result<EduCourse> getCourseDetail(@PathVariable Long courseId) {
        try {
            EduCourse course = courseService.getCourseWithDeptById(courseId);
            if (course == null) {
                return Result.error("课程不存在");
            }
            return Result.success(course);
        } catch (Exception e) {
            log.error("查询课程详情失败", e);
            return Result.error("查询课程详情失败");
        }
    }

    /**
     * 新增课程
     */
    @PostMapping
    @Log(module = "课程管理", content = "新增课程", saveRequest = true, saveResponse = true)
    public Result<Boolean> createCourse(@Valid @RequestBody EduCourse course) {
        try {
            boolean result = courseService.saveCourse(course);
            return result ? Result.success(true) : Result.error("新增课程失败");
        } catch (RuntimeException e) {
            log.error("新增课程失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新课程
     */
    @PutMapping
    @Log(module = "课程管理", content = "更新课程", saveRequest = true, saveResponse = true)
    public Result<Boolean> updateCourse(@Valid @RequestBody EduCourse course) {
        try {
            boolean result = courseService.updateCourse(course);
            return result ? Result.success(true) : Result.error("更新课程失败");
        } catch (RuntimeException e) {
            log.error("更新课程失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/{courseId}")
    @Log(module = "课程管理", content = "删除课程")
    public Result<Boolean> deleteCourse(@PathVariable Long courseId) {
        try {
            boolean result = courseService.deleteCourse(courseId);
            return result ? Result.success(true) : Result.error("删除课程失败");
        } catch (RuntimeException e) {
            log.error("删除课程失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除课程
     */
    @PostMapping("/batch-delete")
    @Log(module = "课程管理", content = "批量删除课程")
    public Result<Boolean> batchDeleteCourses(@RequestBody List<Long> courseIds) {
        try {
            boolean result = courseService.deleteCourses(courseIds);
            return result ? Result.success(true) : Result.error("批量删除课程失败");
        } catch (RuntimeException e) {
            log.error("批量删除课程失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 停用课程
     */
    @PostMapping("/{courseId}/deactivate")
    @Log(module = "课程管理", content = "停用课程", saveRequest = true, saveResponse = true)
    public Result<Boolean> deactivateCourse(@PathVariable Long courseId) {
        try {
            boolean result = courseService.deactivateCourse(courseId);
            return result ? Result.success(true) : Result.error("停用课程失败");
        } catch (RuntimeException e) {
            log.error("停用课程失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 启用课程
     */
    @PostMapping("/{courseId}/activate")
    @Log(module = "课程管理", content = "启用课程", saveRequest = true, saveResponse = true)
    public Result<Boolean> activateCourse(@PathVariable Long courseId) {
        try {
            boolean result = courseService.activateCourse(courseId);
            return result ? Result.success(true) : Result.error("启用课程失败");
        } catch (RuntimeException e) {
            log.error("启用课程失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 检查课程编码是否唯一
     */
    @GetMapping("/checkCodeUnique")
    @Log(module = "课程管理", content = "检查课程编码唯一性", saveResponse = false)
    public Result<Boolean> checkCodeUnique(@RequestParam String code,
                                           @RequestParam(required = false) Long courseId) {
        try {
            EduCourse course = new EduCourse();
            course.setId(courseId);
            course.setCode(code);
            boolean isUnique = courseService.checkCourseCodeUnique(course);
            return Result.success(isUnique);
        } catch (Exception e) {
            log.error("检查课程编码失败", e);
            return Result.error("检查课程编码失败");
        }
    }
}