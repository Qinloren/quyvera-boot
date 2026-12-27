package com.zeeyeh.quyvera.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeeyeh.quyvera.model.domain.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 收藏表 Mapper接口
* @author Qinloren
* @date 2026-12-27 13:48:06
*/
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
    int saveFavorite(@Param("favorite") Favorite favorite);
}




