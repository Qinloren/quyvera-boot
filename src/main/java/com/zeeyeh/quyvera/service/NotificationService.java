package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.Notification;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.dto.notification.NotificationPageQueryDto;
import com.zeeyeh.quyvera.model.vo.NotificationVo;

/**
 * 通知表 Service服务接口
* @author Qinloren
* @date 2026-12-28 15:13:11
*/
public interface NotificationService extends IService<Notification> {

    /**
     * 创建通知
     * @param dto 创建通知参数
     * @return 通知详情
     */
    NotificationVo createNotification(NotificationCreateDto dto);

    /**
     * 获取通知详情
     * @param notificationId 通知Id
     * @param receiverId 接收者Id
      * @return 通知详情
     */
    NotificationVo getNotification(Long notificationId, Long receiverId);

    /**
     * 分页查询通知
     * @param receiverId 接收者Id
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<NotificationVo> pageQuery(Long receiverId, NotificationPageQueryDto dto);

    /**
     * 统计未读通知数量
     * @param receiverId 接收者Id
     * @return 未读通知数量
     */
    Long countUnread(Long receiverId);

    /**
     * 标记通知为已读
     * @param notificationId 通知Id
     * @param receiverId 接收者Id
     */
    void markAsRead(Long notificationId, Long receiverId);

    /**
     * 标记所有通知为已读
     * @param receiverId 接收者Id
     */
    void markAllAsRead(Long receiverId);
}
