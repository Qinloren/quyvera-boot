package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.vo.RegisterVo;
import com.zeeyeh.quyvera.model.vo.UserVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 用户转换器接口
 * @author Qinloren
 * @date 2026/12/21 15:26
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserConvert {

    /**
     * 将用户创建请求参数转换为用户数据库实体对象
     * @param dto 用户创建请求参数
     * @return 用户数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "registerIp", ignore = true)
    @Mapping(target = "lastLoginTime", ignore = true)
    @Mapping(target = "lastLoginIp", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "emailVerified", ignore = true)
    @Mapping(target = "authVersion", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    User toEntity(UserCreateDto dto);

    /**
     * 将用户数据库实体对象转换为用户响应对象
     * @param user 用户数据库实体对象
     * @return 用户响应对象
     */
    UserVo toVo(User user);

    /**
     * 将用户响应对象转换为注册响应对象
     * @param userVo 用户响应对象
     * @return 注册响应对象
     */
    RegisterVo toRegisterVo(UserVo userVo);

    /**
     * 将用户数据库实体对象列表转换为用户响应对象列表
     * @param users 用户数据库实体对象列表
     * @return 用户响应对象列表
     */
    List<UserVo> toVoList(List<User> users);
}
