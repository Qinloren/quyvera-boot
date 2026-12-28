package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Notification;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.vo.NotificationVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 通知转换器接口
 * @author Qinloren
 * @date 2026/12/28 15:28
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface NotificationConvert {

    /**
     * 将通知创建请求参数转换为通知数据库实体对象
     * @param dto 通知创建请求参数
     * @return 通知数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "readTime", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    Notification toEntity(NotificationCreateDto dto);

    /**
     * 将通知数据库实体对象转换为通知响应对象
     * @param notification 通知数据库实体对象
     * @return 通知响应对象
     */
    NotificationVo toVo(Notification notification);

    /**
     * 将通知数据库实体对象列表转换为通知响应对象列表
     * @param notifications 通知数据库实体对象列表
     * @return 通知响应对象列表
     */
    List<NotificationVo> toVoList(List<Notification> notifications);
}
