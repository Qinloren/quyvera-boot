import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementCreateDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementPageQueryDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementUpdateDto;
import com.zeeyeh.quyvera.model.enums.AnnouncementStatus;
import com.zeeyeh.quyvera.model.vo.AnnouncementVo;
import com.zeeyeh.quyvera.service.AnnouncementService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2026/12/28 13:32
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class AnnouncementTests {

    @Autowired
    private AnnouncementService announcementService;
    /**
     * 模拟用户登录
     *
     * @param userId 用户ID
     */
    private void mockLogin(Long userId) {
        DefaultOAuth2AuthenticatedPrincipal principal =
                new DefaultOAuth2AuthenticatedPrincipal(
                        "test-user",
                        Map.of(
                                "sub", userId.toString(),
                                "username", "test-user",
                                "sessionId", "test-session"
                        ),
                        Collections.emptyList()
                );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @BeforeEach
    public void setUp() {
        // 使用一个真实存在的用户ID
        mockLogin(2135046792688046080L);
    }

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 创建公告
     */
    @Test
    public void testCreateAnnouncement() {
        AnnouncementCreateDto dto = new AnnouncementCreateDto();
        dto.setTitle("测试公告");
        dto.setContent("这是一条测试公告内容");

        AnnouncementVo vo = announcementService.createAnnouncement(dto);

        assertNotNull(vo);
        assertNotNull(vo.getId());
    }

    /**
     * 修改公告
     */
    @Test
    public void testUpdateAnnouncement() {
        Long announcementId = createTestAnnouncement();

        AnnouncementUpdateDto dto = new AnnouncementUpdateDto();
        dto.setTitle("修改后的公告标题");
        dto.setContent("修改后的公告内容");

        AnnouncementVo vo = announcementService.updateAnnouncement(
                announcementId, dto);

        assertNotNull(vo);
        assertEquals("修改后的公告标题", vo.getTitle());
        assertEquals("修改后的公告内容", vo.getContent());
    }

    /**
     * 删除公告
     */
    @Test
    public void testDeleteAnnouncement() {
        Long announcementId = createTestAnnouncement();

        announcementService.deleteAnnouncement(announcementId);

        assertNull(announcementService.getById(announcementId));
    }

    /**
     * 获取公告详情
     */
    @Test
    public void testGetAnnouncement() {
        Long announcementId = createTestAnnouncement();

        AnnouncementVo vo =
                announcementService.getAnnouncement(announcementId);

        assertNotNull(vo);
        assertEquals(announcementId, vo.getId());
    }

    /**
     * 发布公告
     */
    @Test
    public void testPublishAnnouncement() {
        Long announcementId = createTestAnnouncement();

        announcementService.publishAnnouncement(announcementId);

        var announcement = announcementService.getById(announcementId);

        assertNotNull(announcement);
        assertEquals(AnnouncementStatus.PUBLISHED,
                announcement.getStatus());
        assertNotNull(announcement.getPublishedTime());
    }

    /**
     * 撤回公告
     */
    @Test
    public void testWithdrawnAnnouncement() {
        Long announcementId = createTestAnnouncement();

        announcementService.publishAnnouncement(announcementId);
        announcementService.withdrawnAnnouncement(announcementId);

        var announcement = announcementService.getById(announcementId);

        assertNotNull(announcement);
        assertEquals(AnnouncementStatus.WITHDRAWN,
                announcement.getStatus());
    }

    /**
     * 设置公告置顶
     */
    @Test
    public void testSetAnnouncementTop() {
        Long announcementId = createTestAnnouncement();

        announcementService.publishAnnouncement(announcementId);

        announcementService.setAnnouncementTop(announcementId, true);

        var announcement = announcementService.getById(announcementId);

        assertTrue(announcement.getIsTop());

        // 取消置顶
        announcementService.setAnnouncementTop(announcementId, false);

        announcement = announcementService.getById(announcementId);

        assertFalse(announcement.getIsTop());
    }

    /**
     * 管理端公告分页查询
     */
    @Test
    public void testPageQueryAnnouncement() {
        AnnouncementPageQueryDto dto = new AnnouncementPageQueryDto();

        dto.setPageNumber(1);
        dto.setPageSize(10);
        dto.setSort("createTime");

        PageResult<AnnouncementVo> result =
                announcementService.pageQueryAnnouncement(dto);

        assertNotNull(result);
        assertNotNull(result.getResults());
        assertTrue(result.getTotal() >= 0);
    }

    /**
     * 前台已发布公告分页查询
     */
    @Test
    public void testPageQueryPublishedAnnouncement() {
        Long announcementId = createTestAnnouncement();

        announcementService.publishAnnouncement(announcementId);

        AnnouncementPageQueryDto dto = new AnnouncementPageQueryDto();
        dto.setPageNumber(1);
        dto.setPageSize(10);
        dto.setSort("createTime");

        PageResult<AnnouncementVo> result =
                announcementService.pageQueryPublishedAnnouncement(dto);

        assertNotNull(result);
        assertNotNull(result.getResults());

        // 前台查询结果只能包含已发布公告
        result.getResults().forEach(vo ->
                assertEquals(AnnouncementStatus.PUBLISHED, vo.getStatus())
        );
    }

    /**
     * 获取最新公告列表
     */
    @Test
    public void testListLatestAnnouncement() {
        Long announcementId = createTestAnnouncement();

        announcementService.publishAnnouncement(announcementId);

        List<AnnouncementVo> list =
                announcementService.listLatestAnnouncement(5);

        assertNotNull(list);
        assertTrue(list.size() <= 5);

        // 最新公告列表只能包含已发布公告
        list.forEach(vo ->
                assertEquals(AnnouncementStatus.PUBLISHED, vo.getStatus())
        );
    }

    /**
     * 创建测试公告，返回公告ID
     */
    private Long createTestAnnouncement() {
        AnnouncementCreateDto dto = new AnnouncementCreateDto();
        dto.setTitle("测试公告标题");
        dto.setContent("测试公告内容");

        AnnouncementVo vo =
                announcementService.createAnnouncement(dto);

        assertNotNull(vo);
        assertNotNull(vo.getId());

        return vo.getId();
    }
}