package com.zeeyeh.quyvera.service;

/**
 * 公告通知异步 Service服务接口
 * @author Qinloren
 * @date 2026/12/28 17:17
 */
public interface AnnouncementNotificationAsyncService {

    /**
     * 发布通知
     * @param announcementId 公告Id
     * @param title 公告标题
     */
    void sendNotification(Long announcementId, String title);
}
