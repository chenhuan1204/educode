package com.workorder.dddframework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workorder.dddframework.domain.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysLogMapper extends BaseMapper<SysLog> {
}
