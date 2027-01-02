import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Role;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.domain.UserRole;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.service.UserRoleService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Qinloren
 * @date 2027/1/1 15:21
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class UserRoleTests {

    @MockitoBean
    private PluginRuntime pluginRuntime;

    @MockitoBean
    private BufferedPluginLogSink bufferedPluginLogSink;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private Snowflake snowflake;

    private String testPrefix;

    @BeforeEach
    void setUp() {
        String uuid = UUID.randomUUID()
                .toString()
                .replace("-", "");

        testPrefix = "TEST_" + uuid.toUpperCase(Locale.ROOT);
    }

    // ==================== 公共工具方法 ====================

    /**
     * 创建测试用户
     */
    private Long createUser() {
        String uuid = UUID.randomUUID()
                .toString()
                .replace("-", "");

        String phone = "13" + String.format(
                Locale.ROOT,
                "%09d",
                Math.floorMod(
                        snowflake.nextId(),
                        1_000_000_000L
                )
        );

        UserCreateDto dto = UserCreateDto.builder()
                .username("user_role_" + uuid.substring(0, 12))
                .password("Test123456")
                .email("user_role_" + uuid + "@example.com")
                .phone(phone)
                .status(UserStatus.NORMAL)
                .build();

        Long userId = userService.createUser(dto).getId();

        assertNotNull(userId);

        return userId;
    }

    /**
     * 创建测试角色
     */
    private Long createRole(
            String suffix,
            Integer sortOrder
    ) {
        Role role = new Role();

        OffsetDateTime now = OffsetDateTime.now();

        role.setId(snowflake.nextId());
        role.setCode(testPrefix + "_ROLE_" + suffix);
        role.setName("测试角色_" + suffix);
        role.setDescription("用户角色关联测试");
        role.setStatus(RoleStatus.ACTIVE);
        role.setBuiltin(false);
        role.setSortOrder(sortOrder);
        role.setCreateTime(now);
        role.setUpdateTime(now);
        role.setDeleted(false);

        assertEquals(1, roleMapper.insert(role));

        return role.getId();
    }

    /**
     * 获取用户认证版本
     */
    private long getAuthVersion(Long userId) {
        User user = userService.getById(userId);

        assertNotNull(user);
        assertNotNull(user.getAuthVersion());

        return user.getAuthVersion();
    }

    /**
     * 查询用户角色关联数量
     */
    private long countUserRoles(Long userId) {
        return userRoleMapper.selectCount(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
        );
    }

    /**
     * 校验业务异常及错误码
     */
    private void assertBusinessException(
            ErrorCode errorCode,
            Executable executable
    ) {
        BusinessException exception = assertThrows(
                BusinessException.class,
                executable
        );

        assertEquals(
                errorCode.getCode(),
                exception.getCode()
        );
    }

    // ==================== 查询测试 ====================

    /**
     * 测试查询用户角色
     */
    @Test
    void testListUserRoles() {
        Long userId = createUser();

        Long firstRoleId = createRole("FIRST", 20);
        Long secondRoleId = createRole("SECOND", 10);

        userRoleService.assignRoles(
                userId,
                List.of(firstRoleId, secondRoleId),
                userId
        );

        List<RoleVo> roles = userRoleService.listUserRoles(userId);

        assertEquals(2, roles.size());

        // RoleService.listRoles 默认按照 sortOrder 升序
        assertEquals(secondRoleId, roles.get(0).getId());
        assertEquals(firstRoleId, roles.get(1).getId());

        assertEquals(RoleStatus.ACTIVE, roles.get(0).getStatus());
        assertEquals(RoleStatus.ACTIVE, roles.get(1).getStatus());
    }

    /**
     * 测试查询没有角色的用户
     */
    @Test
    void testListUserRolesEmpty() {
        Long userId = createUser();

        List<RoleVo> roles = userRoleService.listUserRoles(userId);

        assertNotNull(roles);
        assertTrue(roles.isEmpty());
    }

    /**
     * 测试查询不存在的用户
     */
    @Test
    void testListUserRolesNonexistentUser() {
        assertBusinessException(
                ErrorCode.USER_NOT_EXIST,
                () -> userRoleService.listUserRoles(-1L)
        );
    }

    // ==================== 分配角色测试 ====================

    /**
     * 测试正常分配单个角色
     */
    @Test
    void testAssignSingleRole() {
        Long userId = createUser();
        Long roleId = createRole("SINGLE", 10);

        long version = getAuthVersion(userId);

        userRoleService.assignRoles(
                userId,
                List.of(roleId),
                userId
        );

        assertEquals(1L, countUserRoles(userId));

        UserRole relation = userRoleMapper.selectOne(
                new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId)
                        .eq(UserRole::getRoleId, roleId)
        );

        assertNotNull(relation);
        assertNotNull(relation.getId());
        assertEquals(userId, relation.getUserId());
        assertEquals(roleId, relation.getRoleId());
        assertEquals(userId, relation.getCreateBy());
        assertNotNull(relation.getCreateTime());

        // 认证版本只增加一次
        assertEquals(version + 1, getAuthVersion(userId));
    }

    /**
     * 测试批量分配角色
     */
    @Test
    void testAssignMultipleRoles() {
        Long userId = createUser();

        Long firstRoleId = createRole("BATCH_FIRST", 10);
        Long secondRoleId = createRole("BATCH_SECOND", 20);
        Long thirdRoleId = createRole("BATCH_THIRD", 30);

        long version = getAuthVersion(userId);

        userRoleService.assignRoles(
                userId,
                List.of(
                        firstRoleId,
                        secondRoleId,
                        thirdRoleId
                ),
                userId
        );

        assertEquals(3L, countUserRoles(userId));

        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );

        List<Long> roleIds = userRoleMapper.selectList(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, userId)
                ).stream()
                .map(UserRole::getRoleId)
                .sorted()
                .toList();

        assertEquals(
                List.of(
                        firstRoleId,
                        secondRoleId,
                        thirdRoleId
                ).stream().sorted().toList(),
                roleIds
        );
    }

    /**
     * 测试重复分配角色
     *
     * 不应产生重复关联记录，也不应重复增加认证版本。
     */
    @Test
    void testAssignDuplicateRoles() {
        Long userId = createUser();

        Long firstRoleId = createRole("DUPLICATE_FIRST", 10);
        Long secondRoleId = createRole("DUPLICATE_SECOND", 20);

        long version = getAuthVersion(userId);

        userRoleService.assignRoles(
                userId,
                List.of(
                        firstRoleId,
                        secondRoleId,
                        firstRoleId
                ),
                userId
        );

        assertEquals(2L, countUserRoles(userId));

        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );

        // 重复分配
        userRoleService.assignRoles(
                userId,
                List.of(firstRoleId, secondRoleId),
                userId
        );

        assertEquals(2L, countUserRoles(userId));

        // 不应该再次增加认证版本
        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );
    }

    /**
     * 测试分配禁用角色
     */
    @Test
    void testAssignDisabledRole() {
        Long userId = createUser();
        Long roleId = createRole("DISABLED", 10);

        Role role = roleMapper.selectById(roleId);
        assertNotNull(role);

        role.setStatus(RoleStatus.DISABLED);

        assertEquals(1, roleMapper.updateById(role));

        long version = getAuthVersion(userId);

        assertBusinessException(
                ErrorCode.USER_ROLE_ROLE_DISABLED,
                () -> userRoleService.assignRoles(
                        userId,
                        List.of(roleId),
                        userId
                )
        );

        assertEquals(0L, countUserRoles(userId));

        assertEquals(
                version,
                getAuthVersion(userId)
        );
    }

    /**
     * 测试分配不存在的角色
     */
    @Test
    void testAssignNonexistentRole() {
        Long userId = createUser();
        Long roleId = createRole("EXISTING", 10);

        long version = getAuthVersion(userId);

        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> userRoleService.assignRoles(
                        userId,
                        List.of(roleId, -1L),
                        userId
                )
        );

        // 不允许出现部分分配
        assertEquals(0L, countUserRoles(userId));

        assertEquals(
                version,
                getAuthVersion(userId)
        );
    }

    /**
     * 测试分配空角色集合
     */
    @Test
    void testAssignEmptyRoles() {
        Long userId = createUser();

        long version = getAuthVersion(userId);

        userRoleService.assignRoles(
                userId,
                List.of(),
                userId
        );

        assertEquals(0L, countUserRoles(userId));
        assertEquals(version, getAuthVersion(userId));
    }

    // ==================== 移除角色测试 ====================

    /**
     * 测试正常移除角色
     */
    @Test
    void testRemoveSingleRole() {
        Long userId = createUser();

        Long firstRoleId = createRole("REMOVE_FIRST", 10);
        Long secondRoleId = createRole("REMOVE_SECOND", 20);

        userRoleService.assignRoles(
                userId,
                List.of(firstRoleId, secondRoleId),
                userId
        );

        long version = getAuthVersion(userId);

        userRoleService.removeRoles(
                userId,
                List.of(firstRoleId)
        );

        assertEquals(1L, countUserRoles(userId));

        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );

        assertFalse(
                userRoleMapper.exists(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, userId)
                                .eq(UserRole::getRoleId, firstRoleId)
                )
        );

        assertTrue(
                userRoleMapper.exists(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, userId)
                                .eq(UserRole::getRoleId, secondRoleId)
                )
        );
    }

    /**
     * 测试批量移除角色
     */
    @Test
    void testRemoveMultipleRoles() {
        Long userId = createUser();

        Long firstRoleId = createRole("REMOVE_BATCH_FIRST", 10);
        Long secondRoleId = createRole("REMOVE_BATCH_SECOND", 20);
        Long thirdRoleId = createRole("REMOVE_BATCH_THIRD", 30);

        userRoleService.assignRoles(
                userId,
                List.of(
                        firstRoleId,
                        secondRoleId,
                        thirdRoleId
                ),
                userId
        );

        long version = getAuthVersion(userId);

        userRoleService.removeRoles(
                userId,
                List.of(firstRoleId, secondRoleId)
        );

        assertEquals(1L, countUserRoles(userId));

        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );

        assertTrue(
                userRoleMapper.exists(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, userId)
                                .eq(UserRole::getRoleId, thirdRoleId)
                )
        );
    }

    /**
     * 测试移除不存在的关联
     *
     * 不应增加认证版本。
     */
    @Test
    void testRemoveNonexistentRelation() {
        Long userId = createUser();
        Long roleId = createRole("NOT_ASSIGNED", 10);

        long version = getAuthVersion(userId);

        userRoleService.removeRoles(
                userId,
                List.of(roleId)
        );

        assertEquals(0L, countUserRoles(userId));

        assertEquals(
                version,
                getAuthVersion(userId)
        );
    }

    /**
     * 测试重复移除角色
     */
    @Test
    void testRemoveDuplicateRoles() {
        Long userId = createUser();
        Long roleId = createRole("REMOVE_DUPLICATE", 10);

        userRoleService.assignRoles(
                userId,
                List.of(roleId),
                userId
        );

        long version = getAuthVersion(userId);

        userRoleService.removeRoles(
                userId,
                List.of(roleId)
        );

        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );

        // 再次移除
        userRoleService.removeRoles(
                userId,
                List.of(roleId)
        );

        assertEquals(0L, countUserRoles(userId));

        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );
    }

    /**
     * 测试移除空角色集合
     */
    @Test
    void testRemoveEmptyRoles() {
        Long userId = createUser();

        long version = getAuthVersion(userId);

        userRoleService.removeRoles(
                userId,
                List.of()
        );

        assertEquals(0L, countUserRoles(userId));
        assertEquals(version, getAuthVersion(userId));
    }

    // ==================== 认证版本测试 ====================

    /**
     * 测试不同用户之间的认证版本互不影响
     */
    @Test
    void testAuthVersionIsolation() {
        Long firstUserId = createUser();
        Long secondUserId = createUser();

        Long roleId = createRole("AUTH_ISOLATION", 10);

        long firstVersion = getAuthVersion(firstUserId);
        long secondVersion = getAuthVersion(secondUserId);

        userRoleService.assignRoles(
                firstUserId,
                List.of(roleId),
                firstUserId
        );

        assertEquals(
                firstVersion + 1,
                getAuthVersion(firstUserId)
        );

        assertEquals(
                secondVersion,
                getAuthVersion(secondUserId)
        );

        userRoleService.removeRoles(
                firstUserId,
                List.of(roleId)
        );

        assertEquals(
                firstVersion + 2,
                getAuthVersion(firstUserId)
        );

        assertEquals(
                secondVersion,
                getAuthVersion(secondUserId)
        );
    }
}