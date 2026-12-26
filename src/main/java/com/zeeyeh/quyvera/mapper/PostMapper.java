package com.zeeyeh.quyvera.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.enums.PostMetaFlagType;
import com.zeeyeh.quyvera.model.enums.PostStatType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 帖子表 Mapper 接口
 * @author Qinloren
 * @date  2026-12-24 15:02:22
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {
    int incrementStatCount(@Param("postId") Long postId, @Param("type") PostStatType type);

    int decrementStatCount(@Param("postId") Long postId, @Param("type") PostStatType type);

    int updateMetaFlag(@Param("postId") Long postId, @Param("type") PostMetaFlagType type, @Param("enabled") Boolean enabled);
}




