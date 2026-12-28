import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.mapper.NotificationMapper;
import com.zeeyeh.quyvera.model.domain.Notification;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.dto.notification.NotificationPageQueryDto;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import com.zeeyeh.quyvera.model.vo.NotificationVo;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2026/12/28 17:39
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class NotificationTests {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private UserService userService;

    /**
     * 测试接收者Id
     */
    private Long receiverId;

    /**
     * 初始化测试用户
     */
    @BeforeEach
    void setUp() {
        User user = userService.lambdaQuery()
                .select(User::getId)
                .orderByAsc(User::getId)
                .last("LIMIT 1")
                .one();

        assertNotNull(user, "测试数据库中至少需要存在一个用户");

        receiverId = user.getId();
    }

    /**
     * 创建测试通知
     */
    private NotificationVo createTestNotification(String title) {
        NotificationCreateDto dto = NotificationCreateDto.builder()
                .receiverId(receiverId)
                .type(NotificationType.SYSTEM)
                .targetType(NotificationTargetType.USER)
                .targetId(receiverId)
                .title(title)
                .content("这是一条测试通知")
                .build();

        return notificationService.createNotification(dto);
    }

    // ==================== 创建通知 ====================

    /**
     * 测试创建通知
     */
    @Test
    void testCreateNotification() {
        NotificationVo vo = createTestNotification("测试通知");

        assertNotNull(vo);
        assertNotNull(vo.getId());

        Notification notification = notificationMapper.selectById(vo.getId());

        assertNotNull(notification);
        assertEquals(receiverId, notification.getReceiverId());
        assertEquals(NotificationType.SYSTEM, notification.getType());
        assertEquals(NotificationTargetType.USER, notification.getTargetType());
        assertEquals("测试通知", notification.getTitle());
        assertEquals("这是一条测试通知", notification.getContent());

        // 新通知默认未读
        assertNull(notification.getReadTime());

        // 创建时间不允许为空
        assertNotNull(notification.getCreateTime());
    }

    // ==================== 获取通知详情 ====================

    /**
     * 测试获取通知详情
     */
    @Test
    void testGetNotification() {
        NotificationVo created = createTestNotification("详情测试");

        NotificationVo result = notificationService.getNotification(
                created.getId(),
                receiverId
        );

        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
    }

    // ==================== 分页查询通知 ====================

    /**
     * 测试分页查询通知
     */
    @Test
    void testPageQuery() {
        Long beforeCount = notificationService.countUnread(receiverId);

        createTestNotification("分页测试1");
        createTestNotification("分页测试2");
        createTestNotification("分页测试3");

        NotificationPageQueryDto dto = new NotificationPageQueryDto();
        dto.setPageNumber(1);
        dto.setPageSize(2);
        dto.setSort("createTime");
        dto.setOrder("desc");
        dto.setRead(false);

        PageResult<NotificationVo> result =
                notificationService.pageQuery(receiverId, dto);

        assertNotNull(result);

        // 总记录数增加3
        assertEquals(beforeCount + 3, result.getTotal());

        // 当前页码
        assertEquals(1L, result.getNumber());

        // 每页记录数
        assertEquals(2L, result.getSize());

        // 总页数
        assertTrue(result.getPages() >= 2);

        // 当前页结果数量
        assertEquals(2, result.getResults().size());

        // 是否第一页
        assertTrue(result.isFirst());

        // 是否存在下一页
        assertTrue(result.isNext());
    }

    /**
     * 测试按通知类型分页查询
     */
    @Test
    void testPageQueryByType() {
        createTestNotification("类型测试1");
        createTestNotification("类型测试2");

        NotificationPageQueryDto dto = new NotificationPageQueryDto();
        dto.setPageNumber(1);
        dto.setPageSize(10);
        dto.setType(NotificationType.SYSTEM);

        PageResult<NotificationVo> result =
                notificationService.pageQuery(receiverId, dto);

        assertNotNull(result);
        assertTrue(result.getTotal() >= 2);
    }

    // ==================== 未读通知统计 ====================

    /**
     * 测试统计未读通知数量
     */
    @Test
    void testCountUnread() {
        Long beforeCount = notificationService.countUnread(receiverId);

        createTestNotification("未读测试1");
        createTestNotification("未读测试2");

        Long afterCount = notificationService.countUnread(receiverId);

        assertEquals(beforeCount + 2, afterCount);
    }

    // ==================== 单条通知已读 ====================

    /**
     * 测试标记单条通知为已读
     */
    @Test
    void testMarkAsRead() {
        Long beforeCount = notificationService.countUnread(receiverId);

        NotificationVo vo = createTestNotification("单条已读测试");

        // 标记已读
        notificationService.markAsRead(vo.getId(), receiverId);

        Notification notification = notificationMapper.selectById(vo.getId());

        assertNotNull(notification);
        assertNotNull(notification.getReadTime());

        // 未读数量减少1
        assertEquals(
                beforeCount,
                notificationService.countUnread(receiverId)
        );
    }

    /**
     * 测试重复标记已读
     */
    @Test
    void testMarkAsReadRepeatedly() {
        NotificationVo vo = createTestNotification("重复已读测试");

        notificationService.markAsRead(vo.getId(), receiverId);

        Notification first = notificationMapper.selectById(vo.getId());
        assertNotNull(first.getReadTime());

        // 再次标记已读，不应该报错
        assertDoesNotThrow(() ->
                notificationService.markAsRead(vo.getId(), receiverId)
        );

        Notification second = notificationMapper.selectById(vo.getId());

        assertNotNull(second.getReadTime());
        assertEquals(first.getReadTime(), second.getReadTime());
    }

    // ==================== 全部通知已读 ====================

    /**
     * 测试标记全部通知为已读
     */
    @Test
    void testMarkAllAsRead() {
        createTestNotification("全部已读测试1");
        createTestNotification("全部已读测试2");
        createTestNotification("全部已读测试3");

        // 标记全部已读
        notificationService.markAllAsRead(receiverId);

        // 未读通知数量应该为0
        assertEquals(0L, notificationService.countUnread(receiverId));
    }

    /**
     * 测试重复标记全部已读
     */
    @Test
    void testMarkAllAsReadRepeatedly() {
        createTestNotification("重复全部已读测试");

        notificationService.markAllAsRead(receiverId);

        assertDoesNotThrow(() ->
                notificationService.markAllAsRead(receiverId)
        );

        assertEquals(0L, notificationService.countUnread(receiverId));
    }
}