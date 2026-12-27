package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Favorite;
import com.zeeyeh.quyvera.model.vo.FavoriteVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 收藏转换器接口
 * @author Qinloren
 * @date 2026/12/27 13:53
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FavoriteConvert {

    /**
     * 将收藏数据库实体对象转换为收藏响应对象
     * @param favorite 收藏数据库实体对象
     * @return 收藏响应对象
     */
    FavoriteVo toVo(Favorite favorite);

    /**
     * 将收藏数据库实体对象列表转换为收藏响应对象列表
     * @param favorite 收藏数据库实体对象列表
     * @return 收藏响应对象列表
     */
    List<FavoriteVo> toVoList(List<Favorite> favorite);
}
