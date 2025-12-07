package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.workorder.dddcourse.domain.entity.EduKnowledgePoint;

import java.util.List;

/**
 * 知识点服务接口
 */
public interface EduKnowledgePointService extends IService<EduKnowledgePoint> {

    /**
     * 分页查询知识点列表
     */
    IPage<EduKnowledgePoint> getKnowledgePointPage(Page<EduKnowledgePoint> page, String name, String type, Long courseId, String parentId);

    /**
     * 分页查询知识点列表并构建成树形结构
     */
    IPage<EduKnowledgePoint> getKnowledgePointTreePage(Page<EduKnowledgePoint> page, String name, String type, Long courseId, String parentId);

    /**
     * 根据ID获取知识点详情
     */
    EduKnowledgePoint getKnowledgePointById(String id);

    /**
     * 根据课程ID获取知识点列表
     */
    List<EduKnowledgePoint> getKnowledgePointsByCourseId(Long courseId);

    /**
     * 根据父ID获取知识点列表
     */
    List<EduKnowledgePoint> getKnowledgePointsByParentId(String parentId);

    /**
     * 获取知识点树形结构
     */
    List<EduKnowledgePoint> getKnowledgePointTree(Long courseId);

    /**
     * 新增知识点
     */
    boolean saveKnowledgePoint(EduKnowledgePoint point);

    /**
     * 更新知识点
     */
    boolean updateKnowledgePoint(EduKnowledgePoint point);

    /**
     * 删除知识点
     */
    boolean deleteKnowledgePoint(String id);

    /**
     * 批量删除知识点
     */
    boolean deleteKnowledgePoints(List<String> ids);

    /**
     * 查询知识点列表
     */
    List<EduKnowledgePoint> getKnowledgePoints(String name, String type, Long courseId, String parentId);
}