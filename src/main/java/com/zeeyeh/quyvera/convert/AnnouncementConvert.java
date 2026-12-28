package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Announcement;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementCreateDto;
import com.zeeyeh.quyvera.model.vo.AnnouncementVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 公告转换器
 * @author Qinloren
 * @date 2026/12/28 12:35
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AnnouncementConvert {

    /**
     * 将公告创建请求参数转换为公告数据库实体对象
     * @param dto 公告创建请求参数
     * @return 公告数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "publishedTime", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Announcement toEntity(AnnouncementCreateDto dto);

    /**
     * 将公告数据库实体对象转换为公告响应对象
     * @param announcement 公告数据库实体对象
     * @return 公告响应对象
     */
    AnnouncementVo toVo(Announcement announcement);

    /**
     * 将公告数据库实体对象列表转换为公告响应对象列表
     * @param announcements 公告数据库实体对象列表
     * @return 公告响应对象列表
     */
    List<AnnouncementVo> toVoList(List<Announcement> announcements);
}
