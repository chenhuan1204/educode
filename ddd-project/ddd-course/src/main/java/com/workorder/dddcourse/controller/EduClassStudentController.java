package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.anotation.Log;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddframework.domain.entity.SysUser;
import com.workorder.dddcourse.service.EduClassStudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/edu/classes/{classId}/students")
@RequiredArgsConstructor
@Slf4j
public class EduClassStudentController {

    private final EduClassStudentService classStudentService;

    /**
     * 班级学生分页列表
     */
    @GetMapping("/page")
    @Log(module = "课程班级学生管理", content = "分页查询班级学生", saveResponse = false)
    public Result<IPage<SysUser>> getClassStudents(@PathVariable Long classId,
                                                   @RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize,
                                                   @RequestParam(required = false) String userName) {
        try {
            Page<SysUser> page = new Page<>(pageNum, pageSize);
            IPage<SysUser> result = classStudentService.getClassStudents(page, classId, userName);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询班级学生失败", e);
            return Result.error("查询班级学生失败");
        }
    }

    /**
     * 候选学生分页列表（角色为student，且未在同一课程任一班级）
     */
    @GetMapping("/candidates")
    @Log(module = "课程班级学生管理", content = "分页查询候选学生", saveResponse = false)
    public Result<IPage<SysUser>> getCandidateStudents(@PathVariable Long classId,
                                                       @RequestParam(defaultValue = "1") int pageNum,
                                                       @RequestParam(defaultValue = "10") int pageSize,
                                                       @RequestParam(required = false) String userName) {
        try {
            Page<SysUser> page = new Page<>(pageNum, pageSize);
            IPage<SysUser> result = classStudentService.getCandidateStudents(page, classId, userName);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询候选学生失败", e);
            return Result.error("查询候选学生失败");
        }
    }

    /**
     * 批量添加学生到班级
     */
    @PostMapping("/add")
    @Log(module = "课程班级学生管理", content = "批量添加学生", saveRequest = true, saveResponse = true)
    public Result<Boolean> addStudents(@PathVariable Long classId,
                                       @RequestBody List<Long> userIds) {
        try {
            boolean ok = classStudentService.addStudents(classId, userIds);
            return ok ? Result.success(true) : Result.error("添加学生失败");
        } catch (RuntimeException e) {
            log.error("添加学生失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量从班级移除学生
     */
    @PostMapping("/remove")
    @Log(module = "课程班级学生管理", content = "批量移除学生", saveRequest = true, saveResponse = true)
    public Result<Boolean> removeStudents(@PathVariable Long classId,
                                          @RequestBody List<Long> userIds) {
        try {
            boolean ok = classStudentService.removeStudents(classId, userIds);
            return ok ? Result.success(true) : Result.error("移除学生失败");
        } catch (RuntimeException e) {
            log.error("移除学生失败", e);
            return Result.error(e.getMessage());
        }
    }
}
