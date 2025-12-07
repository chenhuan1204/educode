package com.workorder.dddframework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workorder.dddframework.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    /**
     * 查询用户列表（包含部门信息）
     */
    IPage<SysUser> selectUserPage(Page<SysUser> page,
                                  @Param("userName") String userName,
                                  @Param("deptId") Long deptId,
                                  @Param("status") Integer status);

    /**
     * 根据ID查询用户（包含部门信息）
     */
    SysUser selectUserWithDeptById(@Param("userId") Long userId);

    /**
     * 根据用户名查询用户（包含部门信息）
     */
    SysUser selectUserWithDeptByName(@Param("userName") String userName);
}