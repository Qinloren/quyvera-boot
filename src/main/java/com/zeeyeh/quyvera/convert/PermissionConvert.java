package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Permission;
import com.zeeyeh.quyvera.model.dto.permission.PermissionCreateDto;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 权限转换器接口
 * @author Qinloren
 * @date 2027/1/1 11:53
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PermissionConvert {

    /**
     * 将权限创建参数转换为权限实体
     *
     * @param dto 权限创建参数
     * @return 权限实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sourceType", ignore = true)
    @Mapping(target = "sourceId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Permission toEntity(PermissionCreateDto dto);

    /**
     * 将权限实体转换为权限响应对象
     *
     * @param permission 权限实体
     * @return 权限响应对象
     */
    PermissionVo toVo(Permission permission);

    /**
     * 将权限实体列表转换为权限响应对象列表
     *
     * @param permissions 权限实体列表
     * @return 权限响应对象列表
     */
    List<PermissionVo> toVoList(List<Permission> permissions);
}