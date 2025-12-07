package com.workorder.dddcourse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcore.common.model.Result;
import com.workorder.dddcourse.domain.entity.EduKnowledgePoint;
import com.workorder.dddcourse.service.EduKnowledgePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import lombok.Data;

/**
 * 知识点管理控制器
 */
@RestController
@RequestMapping("/api/knowledge-point")
public class EduKnowledgePointController {

    @Autowired
    private EduKnowledgePointService knowledgePointService;


    /**
     * 分页查询知识点列表并构建成树形结构
     */
    @GetMapping("/page")
    public Result<Page<EduKnowledgePoint>> treePage(
            @RequestParam(value = "page", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "limit", defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String parentId) {
        
        Page<EduKnowledgePoint> page = new Page<>(pageNo, pageSize);
        page = (Page<EduKnowledgePoint>) knowledgePointService.getKnowledgePointTreePage(page, name, type, courseId, parentId);
        return Result.success(page);
    }

    /**
     * 查询知识点列表
     */
    @GetMapping("/list")
    public Result<List<EduKnowledgePoint>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String parentId) {
        
        List<EduKnowledgePoint> points = knowledgePointService.getKnowledgePoints(name, type, courseId, parentId);
        return Result.success(points);
    }

    /**
     * 根据ID获取知识点详情
     */
    @GetMapping("/{id}")
    public Result<EduKnowledgePoint> getById(@PathVariable String id) {
        EduKnowledgePoint point = knowledgePointService.getKnowledgePointById(id);
        if (point == null) {
            return Result.error("知识点不存在");
        }
        return Result.success(point);
    }

    /**
     * 根据课程ID获取知识点列表
     */
    @GetMapping("/by-course/{courseId}")
    public Result<List<EduKnowledgePoint>> getByCourseId(@PathVariable Long courseId) {
        List<EduKnowledgePoint> points = knowledgePointService.getKnowledgePointsByCourseId(courseId);
        return Result.success(points);
    }

    /**
     * 根据父ID获取知识点列表
     */
    @GetMapping("/by-parent/{parentId}")
    public Result<List<EduKnowledgePoint>> getByParentId(@PathVariable String parentId) {
        List<EduKnowledgePoint> points = knowledgePointService.getKnowledgePointsByParentId(parentId);
        return Result.success(points);
    }

    /**
     * 获取知识点树形结构
     */
    @GetMapping("/tree/{courseId}")
    public Result<List<EduKnowledgePoint>> getTree(@PathVariable Long courseId) {
        List<EduKnowledgePoint> tree = knowledgePointService.getKnowledgePointTree(courseId);
        return Result.success(tree);
    }

    /**
     * 新增知识点
     */
    @PostMapping
    public Result<String> save(@RequestBody EduKnowledgePoint point) {
        boolean success = knowledgePointService.saveKnowledgePoint(point);
        return success ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 更新知识点
     */
    @PutMapping
    public Result<String> update(@RequestBody EduKnowledgePoint point) {
        boolean success = knowledgePointService.updateKnowledgePoint(point);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 删除知识点
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable String id) {
        try {
            boolean success = knowledgePointService.deleteKnowledgePoint(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除知识点
     */
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody List<String> ids) {
        try {
            boolean success = knowledgePointService.deleteKnowledgePoints(ids);
            return success ? Result.success("批量删除成功") : Result.error("批量删除失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
}