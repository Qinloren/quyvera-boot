package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.PostType;
import com.zeeyeh.quyvera.model.dto.post.PostTypeCreateDto;
import com.zeeyeh.quyvera.model.vo.PostTypeVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 帖子类型转换器接口
 * @author Qinoren
 * @date 2026/12/26 13:12
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PostTypeConvert {

    /**
     * 将帖子类型创建请求参数转换为帖子类型数据库实体对象
     * @param dto 帖子类型创建请求参数
     * @return 帖子类型数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    PostType toEntity(PostTypeCreateDto dto);

    /**
     * 将帖子类型数据库实体对象转换为帖子类型视图对象
     * @param postType 帖子类型数据库实体对象
     * @return 帖子类型视图对象
     */
    PostTypeVo toVo(PostType postType);

    /**
     * 将帖子类型数据库实体对象列表转换为帖子类型视图对象列表
     * @param postType 帖子类型数据库实体对象列表
     * @return 帖子类型视图对象列表
     */
    List<PostTypeVo> toVoList(List<PostType> postType);
}
