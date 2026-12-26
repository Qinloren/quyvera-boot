package com.zeeyeh.quyvera.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeeyeh.quyvera.model.domain.Like;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 点赞表 Mapper接口
 * @author Qinloren
 * @date 2026-12-26 21:39:45
 */
@Mapper
public interface LikeMapper extends BaseMapper<Like> {
    int saveLike(@Param("like") Like Like);
}




