package com.zeeyeh.quyvera.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeeyeh.quyvera.model.domain.Comment;
import com.zeeyeh.quyvera.model.enums.CommentStatType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 评论表 Mapper 接口
 * @author Qinloren
 * @date  2026-12-26 17:19:19
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    int incrementStatCount(@Param("commentId") Long commentId, @Param("type") CommentStatType type);

    int decrementStatCount(@Param("commentId") Long commentId, @Param("type") CommentStatType type);
}




