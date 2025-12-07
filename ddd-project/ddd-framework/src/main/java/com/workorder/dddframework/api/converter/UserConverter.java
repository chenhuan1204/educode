package com.workorder.dddframework.api.converter;

import com.workorder.dddframework.api.model.User;
import com.workorder.dddframework.domain.entity.SysUser;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserConverter {

    UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

    User toApiModel(User sysUser);

    SysUser toEntity(User user);
}