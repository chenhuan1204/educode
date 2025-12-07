package com.workorder.dddcourse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddcourse.domain.entity.EduKnowledgePoint;
import org.apache.ibatis.annotations.Select;

/**
 * 知识点Mapper接口
 */
public interface EduKnowledgePointMapper extends BaseMapper<EduKnowledgePoint> {
    
    /**
     * 根据父ID查询最大的排序号
     * @param parentId 父ID
     * @return 最大排序号
     */
    @Select("SELECT MAX(order_id) FROM edu_knowledge_point WHERE parent_id = #{parentId} AND del_flag = 0")
    Long selectMaxOrderIdByParentId(String parentId);
}