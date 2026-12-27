import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.auth.UserCreateDto;
import com.zeeyeh.quyvera.model.dto.follow.FollowPageQueryDto;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.FollowUserVo;
import com.zeeyeh.quyvera.model.vo.UserVo;
import com.zeeyeh.quyvera.service.FollowService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2026/12/27 20:25
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
class FollowTests {

    @Autowired
    private FollowService followService;

    @Autowired
    private UserService userService;

    private Long userId;
    private Long targetUserId;
    private Long thirdUserId;

    /**
     * 初始化测试用户
     */
    @BeforeEach
    void setUp() {

        userId = createUser();
        targetUserId = createUser();
        thirdUserId = createUser();

        setCurrentUser(userId);
    }

    /**
     * 清理安全上下文
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * 创建测试用户
     */
    private Long createUser() {

        String uuid = UUID.randomUUID().toString().replace("-", "");
        String suffix = uuid.substring(0, 10);

        UserCreateDto dto = UserCreateDto.builder()
                .username("follow_" + suffix)
                .password("Test123456")
                .phone("13" + uuid.substring(0, 9))
                .email("follow_" + uuid + "@example.com")
                .status(UserStatus.NORMAL)
                .build();

        UserVo userVo = userService.createUser(dto);

        assertNotNull(userVo);
        assertNotNull(userVo.getId());

        return userVo.getId();
    }

    /**
     * 设置当前登录用户
     */
    private void setCurrentUser(Long id) {

        DefaultOAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of(
                        "sub", String.valueOf(id),
                        "username", "follow_test"
                ),
                "sub"
        );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    // ==================== 关注测试 ====================

    /**
     * 测试正常关注
     */
    @Test
    void testFollow() {

        followService.follow(targetUserId);

        assertTrue(followService.isFollowing(targetUserId));
        assertEquals(1L, followService.getFollowCount(userId));
        assertEquals(1L, followService.getFollowerCount(targetUserId));
    }

    /**
     * 测试重复关注
     */
    @Test
    void testFollowAgain() {

        followService.follow(targetUserId);
        followService.follow(targetUserId);

        assertTrue(followService.isFollowing(targetUserId));
        assertEquals(1L, followService.getFollowCount(userId));
        assertEquals(1L, followService.getFollowerCount(targetUserId));
    }

    /**
     * 测试关注自己
     */
    @Test
    void testFollowSelf() {

        assertThrows(
                IllegalArgumentException.class,
                () -> followService.follow(userId)
        );
    }

    /**
     * 测试关注不存在的用户
     */
    @Test
    void testFollowNonexistentUser() {

        assertThrows(
                RuntimeException.class,
                () -> followService.follow(-1L)
        );
    }

    /**
     * 测试关注非法用户ID
     */
    @Test
    void testFollowInvalidUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> followService.follow(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> followService.follow(0L)
        );
    }

    // ==================== 取消关注测试 ====================

    /**
     * 测试正常取消关注
     */
    @Test
    void testUnfollow() {

        followService.follow(targetUserId);

        assertTrue(followService.isFollowing(targetUserId));

        followService.unfollow(targetUserId);

        assertFalse(followService.isFollowing(targetUserId));
        assertEquals(0L, followService.getFollowCount(userId));
        assertEquals(0L, followService.getFollowerCount(targetUserId));
    }

    /**
     * 测试重复取消关注
     */
    @Test
    void testUnfollowAgain() {

        followService.follow(targetUserId);

        followService.unfollow(targetUserId);
        followService.unfollow(targetUserId);

        assertFalse(followService.isFollowing(targetUserId));
        assertEquals(0L, followService.getFollowCount(userId));
    }

    // ==================== 关注状态测试 ====================

    /**
     * 测试关注状态
     */
    @Test
    void testIsFollowing() {

        assertFalse(followService.isFollowing(targetUserId));

        followService.follow(targetUserId);

        assertTrue(followService.isFollowing(targetUserId));
    }

    // ==================== 数量统计测试 ====================

    /**
     * 测试关注数量
     */
    @Test
    void testGetFollowCount() {

        followService.follow(targetUserId);
        followService.follow(thirdUserId);

        assertEquals(2L, followService.getFollowCount(userId));
    }

    /**
     * 测试粉丝数量
     */
    @Test
    void testGetFollowerCount() {

        followService.follow(targetUserId);

        setCurrentUser(thirdUserId);
        followService.follow(targetUserId);

        assertEquals(2L, followService.getFollowerCount(targetUserId));
    }

    // ==================== 分页查询测试 ====================

    /**
     * 测试分页查询关注列表
     */
    @Test
    void testPageFollowing() {

        followService.follow(targetUserId);
        followService.follow(thirdUserId);

        FollowPageQueryDto dto = new FollowPageQueryDto();
        dto.setUserId(userId);
        dto.setPageNumber(1L);
        dto.setPageSize(10L);

        PageResult<FollowUserVo> result =
                followService.pageFollowing(dto);

        assertNotNull(result);
        assertEquals(2L, result.getTotal());
        assertEquals(2, result.getResults().size());

        assertNotNull(result.getResults().get(0).getUser());
        assertNotNull(result.getResults().get(0).getUser().getId());
    }

    /**
     * 测试分页查询粉丝列表
     */
    @Test
    void testPageFollowers() {

        followService.follow(targetUserId);

        setCurrentUser(thirdUserId);
        followService.follow(targetUserId);

        FollowPageQueryDto dto = new FollowPageQueryDto();
        dto.setUserId(targetUserId);
        dto.setPageNumber(1L);
        dto.setPageSize(10L);

        PageResult<FollowUserVo> result =
                followService.pageFollowers(dto);

        assertNotNull(result);
        assertEquals(2L, result.getTotal());
        assertEquals(2, result.getResults().size());

        assertNotNull(result.getResults().get(0).getUser());
        assertNotNull(result.getResults().get(0).getUser().getId());
    }

    /**
     * 测试分页大小
     */
    @Test
    void testPageSize() {

        followService.follow(targetUserId);
        followService.follow(thirdUserId);

        FollowPageQueryDto dto = new FollowPageQueryDto();
        dto.setUserId(userId);
        dto.setPageNumber(1L);
        dto.setPageSize(1L);

        PageResult<FollowUserVo> result =
                followService.pageFollowing(dto);

        assertEquals(1, result.getResults().size());
        assertEquals(2L, result.getTotal());
    }

    // ==================== 互相关注测试 ====================

    /**
     * 测试互相关注
     */
    @Test
    void testMutualFollowing() {

        followService.follow(targetUserId);

        setCurrentUser(targetUserId);
        followService.follow(userId);

        assertTrue(followService.isMutualFollowing(userId, targetUserId));
    }

    /**
     * 测试单向关注
     */
    @Test
    void testNotMutualFollowing() {

        followService.follow(targetUserId);

        assertFalse(followService.isMutualFollowing(userId, targetUserId));
    }

    /**
     * 测试双方都没有关注对方
     */
    @Test
    void testNeitherFollowing() {

        assertFalse(followService.isMutualFollowing(userId, targetUserId));
    }

    /**
     * 测试用户不能与自己构成互相关注
     */
    @Test
    void testMutualFollowingSelf() {

        assertFalse(followService.isMutualFollowing(userId, userId));
    }
}
