package com.workorder.dddcourse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.workorder.dddcourse.domain.entity.EduKnowledgePoint;
import com.workorder.dddcourse.mapper.EduKnowledgePointMapper;
import com.workorder.dddcourse.service.EduKnowledgePointService;
import com.workorder.dddframework.security.util.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识点服务实现类
 */
@Service
public class EduKnowledgePointServiceImpl extends ServiceImpl<EduKnowledgePointMapper, EduKnowledgePoint> implements EduKnowledgePointService {

    @Override
    public IPage<EduKnowledgePoint> getKnowledgePointPage(Page<EduKnowledgePoint> page, String name, String type, Long courseId, String parentId) {
        QueryWrapper<EduKnowledgePoint> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        if (StringUtils.hasText(type)) {
            queryWrapper.eq("type", type);
        }
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        if (parentId != null) {
            queryWrapper.eq("parent_id", parentId);
        }
        queryWrapper.orderByAsc("order_id").orderByDesc("create_time");
        return baseMapper.selectPage(page, queryWrapper);
    }

    /**
     * 分页获取知识点并构建成树形结构
     * @param page 分页对象
     * @param name 知识点名称（模糊查询）
     * @param type 知识点类型
     * @param courseId 课程ID
     * @param parentId 父级ID
     * @return 树形结构的知识点分页数据
     */
    @Override
    public IPage<EduKnowledgePoint> getKnowledgePointTreePage(Page<EduKnowledgePoint> page, String name, String type, Long courseId, String parentId) {
        // 先执行分页查询
        IPage<EduKnowledgePoint> pageResult = getKnowledgePointPage(page, name, type, courseId, parentId);
        
        // 获取当前页的数据
        List<EduKnowledgePoint> records = pageResult.getRecords();
        
        // 如果没有数据，直接返回
        if (records.isEmpty()) {
            return pageResult;
        }
        
        // 将当前页数据构建成树形结构
        List<EduKnowledgePoint> treeRecords = buildKnowledgePointTree(records);
        
        // 设置树形结构数据到分页结果中
        pageResult.setRecords(treeRecords);
        
        return pageResult;
    }

    /**
     * 将扁平的知识点列表构建成树形结构
     * @param points 知识点列表
     * @return 树形结构的知识点列表
     */
    private List<EduKnowledgePoint> buildKnowledgePointTree(List<EduKnowledgePoint> points) {
        // 构建ID到节点的映射
        Map<String, EduKnowledgePoint> pointMap = points.stream()
                .collect(Collectors.toMap(EduKnowledgePoint::getId, point -> {
                    // 确保每个节点都有children列表
                    if (point.getChildren() == null) {
                        point.setChildren(new ArrayList<>());
                    }
                    return point;
                }));
        
        // 构建树形结构
        List<EduKnowledgePoint> rootPoints = new ArrayList<>();
        for (EduKnowledgePoint point : points) {
            // 如果有父节点且父节点在当前列表中，则添加到父节点的children中
            if (point.getParentId() != null && pointMap.containsKey(point.getParentId())) {
                EduKnowledgePoint parent = pointMap.get(point.getParentId());
                parent.getChildren().add(point);
            } else {
                // 否则作为根节点
                rootPoints.add(point);
            }
        }
        
        // 对所有层级的子节点按照orderId和createTime排序
        sortChildrenRecursively(rootPoints);
        
        return rootPoints;
    }

    @Override
    public EduKnowledgePoint getKnowledgePointById(String id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<EduKnowledgePoint> getKnowledgePointsByCourseId(Long courseId) {
        // 获取该课程下所有知识点
        List<EduKnowledgePoint> allPoints = lambdaQuery()
                .eq(EduKnowledgePoint::getCourseId, courseId)
                .orderByAsc(EduKnowledgePoint::getOrderId)
                .orderByDesc(EduKnowledgePoint::getCreateTime)
                .list();
        
        // 构建父节点映射
        Map<String, EduKnowledgePoint> pointMap = allPoints.stream()
                .collect(Collectors.toMap(EduKnowledgePoint::getId, point -> point));
        
        // 构建树结构
        List<EduKnowledgePoint> rootPoints = new ArrayList<>();
        for (EduKnowledgePoint point : allPoints) {
            // 设置父节点名称
            if (point.getParentId() != null && pointMap.containsKey(point.getParentId())) {
                point.setParentName(pointMap.get(point.getParentId()).getName());
            }
            // 根节点（通常parentId为"0"或null）
            if (point.getParentId() == null || point.getParentId().equals("0")) {
                rootPoints.add(point);
            } else {
                // 将非根节点添加到其父节点的子节点列表中
                EduKnowledgePoint parent = pointMap.get(point.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(point);
                }
            }
        }
        
        // 对所有层级的子节点按照orderId和createTime排序
        sortChildrenRecursively(rootPoints);
        
        return rootPoints;
    }

    @Override
    public List<EduKnowledgePoint> getKnowledgePointsByParentId(String parentId) {
        return lambdaQuery()
                .eq(EduKnowledgePoint::getParentId, parentId)
                .orderByAsc(EduKnowledgePoint::getOrderId)
                .orderByDesc(EduKnowledgePoint::getCreateTime)
                .list();
    }

    @Override
    public List<EduKnowledgePoint> getKnowledgePointTree(Long courseId) {
        // 获取该课程下所有知识点
        List<EduKnowledgePoint> allPoints = getKnowledgePointsByCourseId(courseId);
        
        // 构建父节点映射
        Map<String, EduKnowledgePoint> pointMap = allPoints.stream()
                .collect(Collectors.toMap(EduKnowledgePoint::getId, point -> point));
        
        // 构建树结构
        List<EduKnowledgePoint> rootPoints = new ArrayList<>();
        for (EduKnowledgePoint point : allPoints) {
            // 设置父节点名称
            if (point.getParentId() != null && pointMap.containsKey(point.getParentId())) {
                point.setParentName(pointMap.get(point.getParentId()).getName());
            }
            // 根节点（通常parentId为"0"或null）
            if (point.getParentId() == null || point.getParentId().equals("0")) {
                rootPoints.add(point);
            } else {
                // 将非根节点添加到其父节点的子节点列表中
                EduKnowledgePoint parent = pointMap.get(point.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(point);
                }
            }
        }
        
        // 对所有层级的子节点按照orderId和createTime排序
        sortChildrenRecursively(rootPoints);
        
        return rootPoints;
    }

    /**
     * 递归对所有层级的子节点进行排序
     */
    private void sortChildrenRecursively(List<EduKnowledgePoint> points) {
        if (points == null || points.isEmpty()) {
            return;
        }
        
        // 对当前层级的节点进行排序
        points.sort((p1, p2) -> {
            // 首先按orderId排序
            int orderIdCompare = Long.compare(
                p1.getOrderId() != null ? p1.getOrderId() : 0L,
                p2.getOrderId() != null ? p2.getOrderId() : 0L
            );
            if (orderIdCompare != 0) {
                return orderIdCompare;
            }
            // orderId相同时按创建时间倒序排序
            if (p1.getCreateTime() != null && p2.getCreateTime() != null) {
                return p2.getCreateTime().compareTo(p1.getCreateTime());
            }
            return 0;
        });
        
        // 递归对子节点进行排序
        for (EduKnowledgePoint point : points) {
            if (point.getChildren() != null && !point.getChildren().isEmpty()) {
                sortChildrenRecursively(point.getChildren());
            }
        }
    }

    @Override
    public boolean saveKnowledgePoint(EduKnowledgePoint point) {
        // 设置创建时间和更新时间
        if (point.getParentId() == null || point.getParentId().equals("0")) {
            point.setParentId("0");
        }
        // 如果没有提供orderId，则计算同级节点的最大orderId并加1
        if (point.getOrderId() == null) {
            // 使用原生SQL查询获取最大orderId
            Long maxOrderId = baseMapper.selectMaxOrderIdByParentId(point.getParentId());
            point.setOrderId((maxOrderId != null ? maxOrderId : 0L) + 1);
        }
        point.setCreateBy(SecurityUtils.getCurrentUser().get().getUsername());
        point.setUpdateBy(SecurityUtils.getCurrentUser().get().getUsername());
        point.setCreateTime(LocalDateTime.now());
        point.setUpdateTime(LocalDateTime.now());
        point.setDelFlag(0);
        return save(point);
    }

    @Override
    public boolean updateKnowledgePoint(EduKnowledgePoint point) {
        // 设置更新时间
        point.setUpdateTime(LocalDateTime.now());
        return updateById(point);
    }

    @Override
    public boolean deleteKnowledgePoint(String id) {
        // 检查是否有子节点
        List<EduKnowledgePoint> children = getKnowledgePointsByParentId(id);
        if (!children.isEmpty()) {
            throw new RuntimeException("该知识点下存在子节点，无法删除");
        }
        return removeById(id);
    }

    @Override
    public boolean deleteKnowledgePoints(List<String> ids) {
        // 批量删除前检查是否有子节点
        for (String id : ids) {
            List<EduKnowledgePoint> children = getKnowledgePointsByParentId(id);
            if (!children.isEmpty()) {
                throw new RuntimeException("ID为" + id + "的知识点下存在子节点，无法删除");
            }
        }
        return removeByIds(ids);
    }
    /**
     * 查询知识点列表
     */
    /**
     * 查询知识点列表
     */
    @Override
    public List<EduKnowledgePoint> getKnowledgePoints(String name, String type, Long courseId, String parentId) {
        // 查询符合条件的知识点列表
        List<EduKnowledgePoint> list = lambdaQuery()
                .eq(EduKnowledgePoint::getType, type)
                .eq(EduKnowledgePoint::getCourseId, courseId)
                .eq(EduKnowledgePoint::getParentId, parentId)
                .orderByAsc(EduKnowledgePoint::getOrderId)
                .orderByDesc(EduKnowledgePoint::getCreateTime)
                .list();

        // 为每个节点递归查询子节点
        for (EduKnowledgePoint point : list) {
            point.setChildren(getChildKnowledgePoints(point.getId(), type, courseId));
        }

        return list;
    }

    /**
     * 递归获取子知识点
     */
    private List<EduKnowledgePoint> getChildKnowledgePoints(String parentId, String type, Long courseId) {
        List<EduKnowledgePoint> children = lambdaQuery()
                .eq(EduKnowledgePoint::getType, type)
                .eq(EduKnowledgePoint::getCourseId, courseId)
                .eq(EduKnowledgePoint::getParentId, parentId)
                .orderByAsc(EduKnowledgePoint::getOrderId)
                .orderByDesc(EduKnowledgePoint::getCreateTime)
                .list();

        // 递归为每个子节点查询其子节点
        for (EduKnowledgePoint child : children) {
            child.setChildren(getChildKnowledgePoints(child.getId(), type, courseId));
        }

        return children;
    }

}