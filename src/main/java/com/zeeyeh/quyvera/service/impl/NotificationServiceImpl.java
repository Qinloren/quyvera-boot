package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.NotificationConvert;
import com.zeeyeh.quyvera.mapper.NotificationMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Notification;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.dto.notification.NotificationPageQueryDto;
import com.zeeyeh.quyvera.model.vo.NotificationVo;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * 通知 Service服务接口实现
* @author Administrator
* @date 2026-12-28 15:13:11
*/
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    private final NotificationConvert notificationConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Notification, ?>> sortFields = Map.of(
            "readTime", Notification::getReadTime,
            "createTime", Notification::getCreateTime
    );

    public NotificationServiceImpl(NotificationConvert notificationConvert, Snowflake snowflake) {
        this.notificationConvert = notificationConvert;
        this.snowflake = snowflake;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NotificationVo createNotification(NotificationCreateDto dto) {
        Notification notification = notificationConvert.toEntity(dto);
        notification.setId(snowflake.nextId());
        notification.setCreateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(notification), ErrorCode.NOTIFICATION_CREATE_FAILED);
        return notificationConvert.toVo(notification);
    }

    @Override
    public NotificationVo getNotification(Long notificationId, Long receiverId) {
        Notification notification = this.lambdaQuery()
                .eq(Notification::getId, notificationId)
                .eq(Notification::getReceiverId, receiverId)
                .one();
        BusinessAsserts.check(notification == null, ErrorCode.NOTIFICATION_NOT_EXIST);
        return notificationConvert.toVo(notification);
    }

    @Override
    public PageResult<NotificationVo> pageQuery(Long receiverId, NotificationPageQueryDto dto) {
        Page<Notification> notificationPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.orderByDesc(Notification::getId);
        queryWrapper.eq(Notification::getReceiverId, receiverId)
                .eq(dto.getType() != null, Notification::getType, dto.getType());
        if (dto.getRead() != null) {
            if (dto.getRead()) {
                queryWrapper.isNotNull(Notification::getReadTime);
            } else {
                queryWrapper.isNull(Notification::getReadTime);
            }
        }
        Page<Notification> page = this.page(notificationPage, queryWrapper);
        List<NotificationVo> list = notificationConvert.toVoList(page.getRecords());
        return new PageResult<>(
                list,
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getCurrent() == 1,
                page.getCurrent() >= page.getPages(),
                page.hasPrevious(),
                page.hasNext()
        );
    }

    @Override
    public Long countUnread(Long receiverId) {
        return this.lambdaQuery()
                .eq(Notification::getReceiverId, receiverId)
                .isNull(Notification::getReadTime)
                .count();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long notificationId, Long receiverId) {
        if (this.lambdaUpdate()
                .set(Notification::getReadTime, OffsetDateTime.now())
                .eq(Notification::getId, notificationId)
                .eq(Notification::getReceiverId, receiverId)
                .isNull(Notification::getReadTime)
                .update()) {
            return;
        }
        Notification notification = lambdaQuery()
                .eq(Notification::getId, notificationId)
                .eq(Notification::getReceiverId, receiverId)
                .one();
        BusinessAsserts.check(notification == null, ErrorCode.NOTIFICATION_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long receiverId) {
        this.lambdaUpdate()
                .set(Notification::getReadTime, OffsetDateTime.now())
                .eq(Notification::getReceiverId, receiverId)
                .isNull(Notification::getReadTime)
                .update();
    }
}




