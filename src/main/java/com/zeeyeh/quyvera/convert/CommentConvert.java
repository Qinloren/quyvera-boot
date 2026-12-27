package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Comment;
import com.zeeyeh.quyvera.model.dto.comment.CommentCreateDto;
import com.zeeyeh.quyvera.model.dto.comment.CommentPublishDto;
import com.zeeyeh.quyvera.model.vo.CommentVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 评论转换器接口
 * @author Qinloren
 * @date 2026/12/26 17:37
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CommentConvert {

    /**
     * 将评论创建请求参数转换为评论数据库实体对象
     * @param dto 评论创建请求参数
     * @return 评论数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Comment toEntity(CommentCreateDto dto);

    /**
     * 将评论发布请求参数转换为评论数据库实体对象
     * @param dto 评论发布请求参数
     * @return 评论数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "replyUserId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "favoriteCount", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Comment toEntity(CommentPublishDto dto);

    /**
     * 将评论数据库实体对象转换为评论响应对象
     * @param comment 评论数据库实体对象
     * @return 评论响应对象
     */
    CommentVo toVo(Comment comment);

    /**
     * 将评论数据库实体对象列表转换为评论响应对象列表
     * @param comments 评论数据库实体对象列表
     * @return 评论响应对象列表
     */
    List<CommentVo> toVoList(List<Comment> comments);
}
