package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Plate;
import com.zeeyeh.quyvera.model.dto.plate.PlateCreateDto;
import com.zeeyeh.quyvera.model.vo.PlateVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 板块转换器接口
 * @author Qinloren
 * @date 2026/12/23 22:25
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlateConvert {

    /**
     * 将板块创建q请求参数转换为板块数据库实体对象
     * @param dto 板块创建请求参数
     * @return 板块数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sortOrder", ignore = true)
    @Mapping(target = "postCount", ignore = true)
    @Mapping(target = "todayPostCount", ignore = true)
    @Mapping(target = "lastPostTime", ignore = true)
    @Mapping(target = "lastPostTitle", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "moderatorCount", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Plate toEntity(PlateCreateDto dto);

    /**
     * 将板块数据库实体对象转换为板块响应对象
     * @param plate 板块数据库实体对象
     * @return 板块响应对象
     */
    @Mapping(source = "sortOrder", target = "order")
    @Mapping(source = "postCount", target = "meta.postCount")
    @Mapping(source = "todayPostCount", target = "meta.todayPostCount")
    @Mapping(source = "lastPostTime", target = "meta.lastPostTime")
    @Mapping(source = "lastPostTitle", target = "meta.lastPostTitle")
    @Mapping(source = "viewCount", target = "meta.viewCount")
    @Mapping(source = "moderatorCount", target = "meta.moderatorCount")
    PlateVo toVo(Plate plate);

    /**
     * 将板块数据库实体对象列表转换为板块响应对象列表
     * @param plates 板块数据库实体对象列表
     * @return 板块响应对象列表
     */
    List<PlateVo> toVoList(List<Plate> plates);
}
