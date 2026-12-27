package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.dto.post.PostCreateDto;
import com.zeeyeh.quyvera.model.dto.post.PostPublishDto;
import com.zeeyeh.quyvera.model.vo.PostVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 帖子转换器接口
 * @author Qinoren
 * @date 2026/12/26 13:36
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PostConvert {

    /**
     * 将帖子创建请求参数转换为帖子数据库实体对象
     * @param dto 帖子创建请求参数
     * @return 帖子数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "favoriteCount", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Post toEntity(PostCreateDto dto);

    /**
     * 将帖子发布请求参数转换为帖子数据库实体对象
     * @param dto 帖子发布请求参数
     * @return 帖子数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "isTop", ignore = true)
    @Mapping(target = "isEssence", ignore = true)
    @Mapping(target = "isLocked", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "favoriteCount", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Post toEntity(PostPublishDto dto);

    /**
     * 将帖子数据库实体对象转换为帖子视图对象
     * @param post 帖子数据库实体对象
     * @return 帖子视图对象
     */
    PostVo toVo(Post post);

    /**
     * 将帖子数据库实体对象列表转换为帖子视图对象列表
     * @param post 帖子数据库实体对象列表
     * @return 帖子视图对象列表
     */
    List<PostVo> toVoList(List<Post> post);
}
