package com.workorder.dddframework.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddframework.domain.entity.UserMybatis;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMybatisMapper extends BaseMapper<UserMybatis> {
}
