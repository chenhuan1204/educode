package com.workorder.dddcourse.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddcourse.domain.entity.EduKnowledgePoint;
import com.workorder.dddcourse.service.impl.EduKnowledgePointServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest
public class EduKnowledgePointServiceTest {

    @Resource
    private EduKnowledgePointService knowledgePointService;

    @Test
    public void testGetKnowledgePointTreePage() {
        // 创建分页对象
        Page<EduKnowledgePoint> page = new Page<>(1, 10);
        
        // 调用分页树形结构查询方法
        Page<EduKnowledgePoint> result = (Page<EduKnowledgePoint>) knowledgePointService.getKnowledgePointTreePage(page, null, null, 1L, null);
        
        // 输出结果
        System.out.println("总记录数: " + result.getTotal());
        System.out.println("当前页记录数: " + result.getRecords().size());
        
        // 遍历输出树形结构
        for (EduKnowledgePoint point : result.getRecords()) {
            printTree(point, 0);
        }
    }
    
    /**
     * 递归打印树形结构
     */
    private void printTree(EduKnowledgePoint point, int level) {
        // 打印缩进
        for (int i = 0; i < level; i++) {
            System.out.print("  ");
        }
        
        // 打印节点信息
        System.out.println("- " + point.getName() + " (ID: " + point.getId() + ", ParentID: " + point.getParentId() + ")");
        
        // 递归打印子节点
        if (point.getChildren() != null && !point.getChildren().isEmpty()) {
            for (EduKnowledgePoint child : point.getChildren()) {
                printTree(child, level + 1);
            }
        }
    }
}