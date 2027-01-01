package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Role;
import com.zeeyeh.quyvera.model.dto.role.RoleCreateDto;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 角色转换器接口
 * @author Qinloren
 * @date 2027/1/1 00:14
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleConvert {

    /**
     * 将角色创建请求参数转换为角色实体对象
     * @param dto 角色创建请求参数
     * @return 角色实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "builtin", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Role toEntity(RoleCreateDto dto);

    /**
     * 将角色实体对象转换为角色响应对象
     * @param role 角色实体对象
     * @return 角色响应对象
     */
    RoleVo toVo(Role role);

    /**
     * 将角色实体列表转换为角色响应对象列表
     * @param roles 角色实体对象列表
     * @return 角色响应对象列表
     */
    List<RoleVo> toVoList(List<Role> roles);
}