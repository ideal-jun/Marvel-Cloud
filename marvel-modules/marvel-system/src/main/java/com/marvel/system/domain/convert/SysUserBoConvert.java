package com.marvel.system.domain.convert;

import io.github.linpeilie.BaseMapper;
import com.marvel.system.api.domain.bo.RegisterUserRequest;
import com.marvel.system.domain.bo.SysUserBo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * 用户信息转换器
 *
 * @author zhujie
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SysUserBoConvert extends BaseMapper<RegisterUserRequest, SysUserBo> {

    /**
     * 注册信息转换为用户业务对象
     *
     * @param registration 待转换对象
     * @return 转换后对象
     */
    @Mapping(target = "roleIds", ignore = true)
    @Mapping(target = "postIds", ignore = true)
    SysUserBo convert(RegisterUserRequest registration);
}
