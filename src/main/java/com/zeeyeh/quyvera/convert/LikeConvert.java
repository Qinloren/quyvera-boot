package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Like;
import com.zeeyeh.quyvera.model.vo.LikeVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 点赞转换器接口
 * @author Qinloren
 * @date 2026/12/26 21:50
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LikeConvert {

    /**
     * 将点赞数据库实体对象转换为点赞响应对象
     * @param like 点赞数据库实体对象
     * @return 点赞响应对象
     */
    LikeVo toVo(Like like);

    /**
     * 将点赞数据库实体对象列表转换为点赞响应对象列表
     * @param likes 点赞数据库实体对象列表
     * @return 点赞响应对象列表
     */
    List<LikeVo> toVoList(List<Like> likes);
}
