package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.notification.NotificationPageQueryDto;
import com.zeeyeh.quyvera.model.vo.NotificationVo;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/12/28 16:03
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public PageResult<NotificationVo> pageQuery(@Valid @ModelAttribute NotificationPageQueryDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return notificationService.pageQuery(userId, dto);
    }

    @GetMapping("/{nid}")
    public NotificationVo getNotification(@PathVariable("nid") Long notificationId) {
        Long userId = SecurityUtil.getCurrentUserId();
        return notificationService.getNotification(notificationId, userId);
    }

    @GetMapping("/unread/count")
    public Long countUnread() {
        Long userId = SecurityUtil.getCurrentUserId();
        return notificationService.countUnread(userId);
    }

    @PostMapping("/{nid}/read")
    public void markAsRead(@PathVariable("nid") Long notificationId) {
        Long userId = SecurityUtil.getCurrentUserId();
        notificationService.markAsRead(notificationId, userId);
    }

    @PostMapping("/readall")
    public void markAllAsRead() {
        Long userId = SecurityUtil.getCurrentUserId();
        notificationService.markAllAsRead(userId);
    }
}
