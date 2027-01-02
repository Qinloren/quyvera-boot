import cn.hutool.core.lang.Snowflake;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.service.SecurityUserDetailsService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spring Security 用户详情加载测试
 *
 * @author Qinloren
 * @date 2027/1/1 15:40
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class SecurityUserDetailsServiceTests {

    @MockitoBean
    private PluginRuntime pluginRuntime;

    @MockitoBean
    private BufferedPluginLogSink bufferedPluginLogSink;

    @Autowired
    private SecurityUserDetailsService securityUserDetailsService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private Snowflake snowflake;

    private String testPrefix;

    private String permissionCodePrefix;

    @BeforeEach
    void setUp() {
        String uuid = UUID.randomUUID()
                .toString()
                .replace("-", "");

        testPrefix = "TEST_" + uuid.toUpperCase(Locale.ROOT);

        permissionCodePrefix = "test_" + uuid.toLowerCase(Locale.ROOT);
    }

    // ==================== 公共工具方法 ====================

    /**
     * 创建测试用户
     */
    private User createUser() {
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
                .username("security_" + uuid.substring(0, 12))
                .password("Test123456")
                .email("security_" + uuid + "@example.com")
                .phone(phone)
                .status(UserStatus.NORMAL)
                .build();

        Long userId = userService.createUser(dto).getId();

        User user = userService.getById(userId);

        assertNotNull(user);

        return user;
    }

    /**
     * 创建测试角色
     */
    private Long createRole(String suffix) {
        Role role = new Role();

        OffsetDateTime now = OffsetDateTime.now();

        role.setId(snowflake.nextId());
        role.setCode(testPrefix + "_ROLE_" + suffix);
        role.setName("测试角色_" + suffix);
        role.setDescription("Security权限加载测试");
        role.setStatus(RoleStatus.ACTIVE);
        role.setBuiltin(false);
        role.setSortOrder(0);
        role.setCreateTime(now);
        role.setUpdateTime(now);
        role.setDeleted(false);

        assertEquals(1, roleMapper.insert(role));

        return role.getId();
    }

    /**
     * 创建测试权限
     */
    private Long createPermission(
            String suffix,
            PermissionSourceType sourceType
    ) {
        Permission permission = new Permission();

        OffsetDateTime now = OffsetDateTime.now();

        permission.setId(snowflake.nextId());
        permission.setCode(
                permissionCodePrefix + ":" + suffix.toLowerCase(Locale.ROOT)
        );
        permission.setName(testPrefix + "_" + suffix);
        permission.setDescription("Security权限加载测试");
        permission.setModule("test");
        permission.setSourceType(sourceType);
        permission.setSourceId(
                sourceType == PermissionSourceType.PLUGIN
                        ? "test-plugin"
                        : "custom"
        );
        permission.setStatus(PermissionStatus.ACTIVE);
        permission.setSortOrder(0);
        permission.setCreateTime(now);
        permission.setUpdateTime(now);
        permission.setDeleted(false);

        assertEquals(1, permissionMapper.insert(permission));

        return permission.getId();
    }

    /**
     * 创建用户角色关联
     */
    private void bindUserRole(Long userId, Long roleId) {
        UserRole relation = new UserRole();

        relation.setId(snowflake.nextId());
        relation.setUserId(userId);
        relation.setRoleId(roleId);
        relation.setCreateBy(userId);
        relation.setCreateTime(OffsetDateTime.now());

        assertEquals(1, userRoleMapper.insert(relation));
    }

    /**
     * 创建角色权限关联
     */
    private void bindRolePermission(
            Long roleId,
            Long permissionId,
            Long createBy
    ) {
        RolePermission relation = new RolePermission();

        relation.setId(snowflake.nextId());
        relation.setRoleId(roleId);
        relation.setPermissionId(permissionId);
        relation.setCreateBy(createBy);
        relation.setCreateTime(OffsetDateTime.now());

        assertEquals(1, rolePermissionMapper.insert(relation));
    }

    /**
     * 获取用户权限编码集合
     */
    private Set<String> getAuthorities(SecurityUser user) {
        return user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    /**
     * 加载测试用户
     */
    private SecurityUser loadUser(User user) {
        return (SecurityUser) securityUserDetailsService
                .loadUserByUsername(user.getUsername());
    }

    // ==================== 用户信息加载测试 ====================

    /**
     * 测试正常加载用户信息
     */
    @Test
    void testLoadUserInformation() {
        User user = createUser();

        SecurityUser securityUser = loadUser(user);

        assertNotNull(securityUser);

        assertEquals(user.getId(), securityUser.getId());
        assertEquals(user.getUsername(), securityUser.getUsername());
        assertEquals(user.getPassword(), securityUser.getPassword());
        assertEquals(user.getStatus(), securityUser.getStatus());
        assertEquals(user.getAuthVersion(), securityUser.getAuthVersion());

        assertTrue(securityUser.getAuthorities().isEmpty());
    }

    /**
     * 测试不存在的用户
     */
    @Test
    void testLoadNonexistentUser() {
        assertThrows(
                UsernameNotFoundException.class,
                () -> securityUserDetailsService.loadUserByUsername(
                        "missing_" + UUID.randomUUID()
                )
        );
    }

    // ==================== 权限加载测试 ====================

    /**
     * 测试没有角色的用户
     */
    @Test
    void testLoadUserWithoutRoles() {
        User user = createUser();

        SecurityUser securityUser = loadUser(user);

        assertTrue(securityUser.getAuthorities().isEmpty());
    }

    /**
     * 测试单角色权限加载
     */
    @Test
    void testLoadUserSingleRolePermissions() {
        User user = createUser();

        Long roleId = createRole("SINGLE");

        Long firstPermissionId = createPermission(
                "post_create",
                PermissionSourceType.CUSTOM
        );

        Long secondPermissionId = createPermission(
                "post_delete",
                PermissionSourceType.CUSTOM
        );

        bindUserRole(user.getId(), roleId);

        bindRolePermission(roleId, firstPermissionId, user.getId());
        bindRolePermission(roleId, secondPermissionId, user.getId());

        SecurityUser securityUser = loadUser(user);

        assertEquals(
                Set.of(
                        permissionCodePrefix + ":post_create",
                        permissionCodePrefix + ":post_delete"
                ),
                getAuthorities(securityUser)
        );
    }

    /**
     * 测试多角色权限合并
     */
    @Test
    void testLoadUserMultipleRolePermissions() {
        User user = createUser();

        Long firstRoleId = createRole("FIRST");
        Long secondRoleId = createRole("SECOND");

        Long firstPermissionId = createPermission(
                "post_create",
                PermissionSourceType.CUSTOM
        );

        Long secondPermissionId = createPermission(
                "post_delete",
                PermissionSourceType.CUSTOM
        );

        Long thirdPermissionId = createPermission(
                "user_list",
                PermissionSourceType.CUSTOM
        );

        bindUserRole(user.getId(), firstRoleId);
        bindUserRole(user.getId(), secondRoleId);

        // 第一个角色拥有两个权限
        bindRolePermission(
                firstRoleId,
                firstPermissionId,
                user.getId()
        );

        bindRolePermission(
                firstRoleId,
                secondPermissionId,
                user.getId()
        );

        // 第二个角色拥有两个权限，其中一个与第一个角色重复
        bindRolePermission(
                secondRoleId,
                firstPermissionId,
                user.getId()
        );

        bindRolePermission(
                secondRoleId,
                thirdPermissionId,
                user.getId()
        );

        SecurityUser securityUser = loadUser(user);

        assertEquals(
                Set.of(
                        permissionCodePrefix + ":post_create",
                        permissionCodePrefix + ":post_delete",
                        permissionCodePrefix + ":user_list"
                ),
                getAuthorities(securityUser)
        );

        // 重复权限只保留一份
        assertEquals(3, securityUser.getAuthorities().size());
    }

    /**
     * 测试禁用角色的权限不会加载
     */
    @Test
    void testLoadUserExcludeDisabledRole() {
        User user = createUser();

        Long activeRoleId = createRole("ACTIVE");
        Long disabledRoleId = createRole("DISABLED");

        Long activePermissionId = createPermission(
                "active_permission",
                PermissionSourceType.CUSTOM
        );

        Long disabledPermissionId = createPermission(
                "disabled_role_permission",
                PermissionSourceType.CUSTOM
        );

        bindUserRole(user.getId(), activeRoleId);
        bindUserRole(user.getId(), disabledRoleId);

        bindRolePermission(
                activeRoleId,
                activePermissionId,
                user.getId()
        );

        bindRolePermission(
                disabledRoleId,
                disabledPermissionId,
                user.getId()
        );

        Role disabledRole = roleMapper.selectById(disabledRoleId);
        disabledRole.setStatus(RoleStatus.DISABLED);

        assertEquals(1, roleMapper.updateById(disabledRole));

        SecurityUser securityUser = loadUser(user);

        assertEquals(
                Set.of(permissionCodePrefix + ":active_permission"),
                getAuthorities(securityUser)
        );
    }

    /**
     * 测试禁用权限不会加载
     */
    @Test
    void testLoadUserExcludeDisabledPermission() {
        User user = createUser();

        Long roleId = createRole("PERMISSION_STATUS");

        Long activePermissionId = createPermission(
                "active_permission",
                PermissionSourceType.CUSTOM
        );

        Long disabledPermissionId = createPermission(
                "disabled_permission",
                PermissionSourceType.CUSTOM
        );

        bindUserRole(user.getId(), roleId);

        bindRolePermission(
                roleId,
                activePermissionId,
                user.getId()
        );

        bindRolePermission(
                roleId,
                disabledPermissionId,
                user.getId()
        );

        Permission disabledPermission =
                permissionMapper.selectById(disabledPermissionId);

        disabledPermission.setStatus(PermissionStatus.DISABLED);

        assertEquals(
                1,
                permissionMapper.updateById(disabledPermission)
        );

        SecurityUser securityUser = loadUser(user);

        assertEquals(
                Set.of(permissionCodePrefix + ":active_permission"),
                getAuthorities(securityUser)
        );
    }

    /**
     * 测试插件来源权限正常加载
     */
    @Test
    void testLoadUserPluginPermissions() {
        User user = createUser();

        Long roleId = createRole("PLUGIN");

        Long pluginPermissionId = createPermission(
                "plugin_execute",
                PermissionSourceType.PLUGIN
        );

        bindUserRole(user.getId(), roleId);

        bindRolePermission(
                roleId,
                pluginPermissionId,
                user.getId()
        );

        SecurityUser securityUser = loadUser(user);

        assertEquals(
                Set.of(permissionCodePrefix + ":plugin_execute"),
                getAuthorities(securityUser)
        );
    }
}
