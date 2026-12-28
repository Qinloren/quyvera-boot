import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.domain.Notification;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import com.zeeyeh.quyvera.service.AnnouncementNotificationAsyncService;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * @author Qinloren
 * @date 2026/12/28 17:47
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
public class NotificationAsyncTests {

    @Autowired
    private AnnouncementNotificationAsyncService asyncService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Autowired
    private Snowflake snowflake;

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 测试过程中创建的公告Id
     */
    private final Set<Long> testAnnouncementIds =
            ConcurrentHashMap.newKeySet();

    /**
     * 异步线程池
     */
    private ThreadPoolTaskExecutor executor;

    /**
     * 测试用户Id集合
     */
    private List<Long> userIds;

    @BeforeEach
    void setUp() {
        executor = (ThreadPoolTaskExecutor)
                applicationContext.getBean(
                        "announcementNotificationExecutor"
                );

        // 获取全部测试用户Id
        userIds = userService.lambdaQuery()
                .select(User::getId)
                .orderByAsc(User::getId)
                .list()
                .stream()
                .map(User::getId)
                .toList();

        assertFalse(userIds.isEmpty(), "测试数据库至少需要存在一个用户");
    }

    /**
     * 生成测试公告Id
     */
    private Long createAnnouncementId() {
        Long announcementId = snowflake.nextId();
        testAnnouncementIds.add(announcementId);
        return announcementId;
    }

    /**
     * 查询公告对应的通知数量
     */
    private long countNotifications(Long announcementId) {
        return notificationService.lambdaQuery()
                .eq(Notification::getType, NotificationType.SYSTEM)
                .eq(Notification::getTargetType, NotificationTargetType.ANNOUNCEMENT)
                .eq(Notification::getTargetId, announcementId)
                .count();
    }

    /**
     * 查询公告对应的通知记录
     */
    private List<Notification> listNotifications(Long announcementId) {
        return notificationService.lambdaQuery()
                .eq(Notification::getType, NotificationType.SYSTEM)
                .eq(Notification::getTargetType, NotificationTargetType.ANNOUNCEMENT)
                .eq(Notification::getTargetId, announcementId)
                .list();
    }

    /**
     * 等待通知数量达到预期
     * 使用轮询，不使用固定等待时间
     */
    private void awaitNotificationCount(Long announcementId, long expected) {
        long deadline = System.currentTimeMillis() + 120_000;

        while (System.currentTimeMillis() < deadline) {
            if (countNotifications(announcementId) >= expected) {
                return;
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("等待公告通知时线程被中断");
            }
        }

        fail("等待公告通知超时，公告Id: " + announcementId
                + "，预期数量: " + expected
                + "，实际数量: " + countNotifications(announcementId));
    }

    /**
     * 等待异步线程池完成任务
     */
    private void awaitExecutorIdle() {
        long deadline = System.currentTimeMillis() + 120_000;
        long idleSince = -1;

        while (System.currentTimeMillis() < deadline) {
            boolean idle = executor.getActiveCount() == 0
                    && executor.getThreadPoolExecutor()
                    .getQueue().isEmpty();

            if (idle) {
                if (idleSince < 0) {
                    idleSince = System.currentTimeMillis();
                }

                // 连续空闲300ms，确认任务已经结束
                if (System.currentTimeMillis() - idleSince >= 300) {
                    return;
                }
            } else {
                idleSince = -1;
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("等待异步线程池时线程被中断");
            }
        }

        fail("等待异步线程池执行完成超时");
    }

    /**
     * 清理测试数据
     */
    @AfterEach
    void tearDown() {
        awaitExecutorIdle();

        if (!testAnnouncementIds.isEmpty()) {
            notificationService.remove(
                    new LambdaQueryWrapper<Notification>()
                            .eq(Notification::getType, NotificationType.SYSTEM)
                            .eq(Notification::getTargetType, NotificationTargetType.ANNOUNCEMENT)
                            .in(Notification::getTargetId, testAnnouncementIds)
            );
        }
    }

    // ==================== 正常发送 ====================

    /**
     * 测试向所有用户发送公告通知
     */
    @Test
    void testSendNotificationToAllUsers() {
        Long announcementId = createAnnouncementId();
        String title = "公告异步发送测试";

        // 启动异步任务
        asyncService.sendNotification(announcementId, title);

        // 等待通知全部创建
        awaitNotificationCount(announcementId, userIds.size());
        awaitExecutorIdle();

        List<Notification> notifications =
                listNotifications(announcementId);

        assertEquals(userIds.size(), notifications.size());

        // 验证接收者是否完整
        Set<Long> actualReceiverIds = notifications.stream()
                .map(Notification::getReceiverId)
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(new HashSet<>(userIds), actualReceiverIds);

        // 验证通知字段
        for (Notification notification : notifications) {
            assertEquals(NotificationType.SYSTEM, notification.getType());
            assertEquals(
                    NotificationTargetType.ANNOUNCEMENT,
                    notification.getTargetType()
            );
            assertEquals(announcementId, notification.getTargetId());
            assertEquals(title, notification.getTitle());
            assertEquals(
                    "有一条新公告发布，点击查看详情。",
                    notification.getContent()
            );
            assertNotNull(notification.getCreateTime());
            assertNull(notification.getReadTime());
        }
    }

    // ==================== 重复发送 ====================

    /**
     * 测试重复发送不会创建重复通知
     */
    @Test
    void testRepeatedSendDoesNotDuplicate() {
        Long announcementId = createAnnouncementId();
        String title = "重复发送测试";

        // 第一次发送
        asyncService.sendNotification(announcementId, title);

        awaitNotificationCount(announcementId, userIds.size());
        awaitExecutorIdle();

        long firstCount = countNotifications(announcementId);

        assertEquals(userIds.size(), firstCount);

        // 第二次发送
        asyncService.sendNotification(announcementId, title);

        awaitExecutorIdle();

        long secondCount = countNotifications(announcementId);

        // 数量不应该发生变化
        assertEquals(firstCount, secondCount);
    }

    // ==================== 部分发送后重新执行 ====================

    /**
     * 测试已经收到通知的用户会被跳过
     */
    @Test
    void testSkipAlreadyNotifiedUsers() {
        Long announcementId = createAnnouncementId();
        String title = "部分发送测试";

        // 先给第一个用户创建一条通知
        Notification existing = new Notification();

        existing.setId(snowflake.nextId());
        existing.setReceiverId(userIds.getFirst());
        existing.setType(NotificationType.SYSTEM);
        existing.setTargetType(NotificationTargetType.ANNOUNCEMENT);
        existing.setTargetId(announcementId);
        existing.setTitle(title);
        existing.setContent("有一条新公告发布，点击查看详情。");
        existing.setCreateTime(OffsetDateTime.now());

        assertTrue(notificationService.save(existing));

        // 再次执行异步发送
        asyncService.sendNotification(announcementId, title);

        awaitNotificationCount(announcementId, userIds.size());
        awaitExecutorIdle();

        List<Notification> notifications =
                listNotifications(announcementId);

        // 每个用户只有一条通知
        assertEquals(userIds.size(), notifications.size());

        Set<Long> receiverIds = notifications.stream()
                .map(Notification::getReceiverId)
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(new HashSet<>(userIds), receiverIds);

        // 原有通知仍然存在，没有被覆盖
        long existingCount = notifications.stream()
                .filter(item -> item.getReceiverId().equals(userIds.getFirst()))
                .count();

        assertEquals(1, existingCount);
    }

    // ==================== 并发发送 ====================

    /**
     * 测试同一公告重复并发触发
     */
    @Test
    void testConcurrentSendDoesNotDuplicate() {
        Long announcementId = createAnnouncementId();
        String title = "并发发送测试";

        // 连续触发两次
        asyncService.sendNotification(announcementId, title);
        asyncService.sendNotification(announcementId, title);

        awaitNotificationCount(announcementId, userIds.size());
        awaitExecutorIdle();

        List<Notification> notifications =
                listNotifications(announcementId);

        assertEquals(userIds.size(), notifications.size());

        Set<Long> receiverIds = notifications.stream()
                .map(Notification::getReceiverId)
                .collect(java.util.stream.Collectors.toSet());

        // 接收者不能重复
        assertEquals(userIds.size(), receiverIds.size());
        assertEquals(new HashSet<>(userIds), receiverIds);
    }

    // ==================== 批量发送 ====================

    /**
     * 测试超过1000个用户时的分页批量发送
     *
     * 如果测试数据库用户不足1001个，则跳过
     */
    @Test
    void testBatchSendMoreThan1000Users() {
        assumeTrue(
                userIds.size() > 1000,
                "当前测试用户不足1001个，跳过多批次测试"
        );

        Long announcementId = createAnnouncementId();
        String title = "多批次发送测试";

        asyncService.sendNotification(announcementId, title);

        awaitNotificationCount(announcementId, userIds.size());
        awaitExecutorIdle();

        List<Notification> notifications =
                listNotifications(announcementId);

        assertEquals(userIds.size(), notifications.size());

        Set<Long> receiverIds = notifications.stream()
                .map(Notification::getReceiverId)
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(new HashSet<>(userIds), receiverIds);
    }
}
