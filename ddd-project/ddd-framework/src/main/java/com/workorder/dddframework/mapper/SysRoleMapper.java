package com.workorder.dddframework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddframework.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
    List<SysRole> selectRolesByUserId(String userId);
}