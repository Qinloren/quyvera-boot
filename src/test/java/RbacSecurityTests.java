import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.zeeyeh.quyvera.model.vo.LoginVo;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.service.LoginSessionService;
import com.zeeyeh.quyvera.service.SecurityUserDetailsService;
import com.zeeyeh.quyvera.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @author Qinloren
 * @date 2027/1/1 16:18
 */
@SpringBootTest(
        classes = Application.class,
        properties = "quyvera.auth.enabled=true"
)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
public class RbacSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private SecurityUserDetailsService securityUserDetailsService;

    @Autowired
    private LoginSessionService loginSessionService;

    @Autowired
    private Snowflake snowflake;

    @MockitoBean
    private PluginRuntime pluginRuntime;

    @MockitoBean
    private BufferedPluginLogSink bufferedPluginLogSink;

    private String uuid;

    private String roleCodePrefix;

    private String permissionCodePrefix;

    /**
     * 测试创建的 Redis 会话
     */
    private final List<String> sessionIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID()
                .toString()
                .replace("-", "");

        roleCodePrefix = "RBAC_" + uuid.toUpperCase(Locale.ROOT);

        permissionCodePrefix = "rbac_" + uuid.toLowerCase(Locale.ROOT);
    }

    @AfterEach
    void cleanSessions() {
        sessionIds.forEach(loginSessionService::revoke);
        sessionIds.clear();
    }

    // =====================================================
    // 测试工具方法
    // =====================================================

    /**
     * 创建测试用户
     */
    private Long createUser() {

        String username = "rbac_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16);

        String phone = "13" + String.format(
                Locale.ROOT,
                "%09d",
                Math.floorMod(
                        snowflake.nextId(),
                        1_000_000_000L
                )
        );

        UserCreateDto dto = UserCreateDto.builder()
                .username(username)
                .password("Test123456")
                .email(username + "@example.com")
                .phone(phone)
                .status(UserStatus.NORMAL)
                .build();

        return userService.createUser(dto).getId();
    }

    /**
     * 创建测试角色
     */
    private Long createRole() {

        Role role = new Role();

        OffsetDateTime now = OffsetDateTime.now();

        String roleCode = (
                roleCodePrefix + "_"
                        + UUID.randomUUID().toString().substring(0, 8)
        ).toUpperCase(Locale.ROOT);

        role.setId(snowflake.nextId());
        role.setCode(roleCode);
        role.setName("RBAC测试角色");
        role.setDescription("RBAC权限测试");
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
    private Long createPermission(String code) {

        Permission permission = new Permission();

        OffsetDateTime now = OffsetDateTime.now();

        permission.setId(snowflake.nextId());
        permission.setCode(permissionCodePrefix + ":" + code);
        permission.setName("RBAC测试权限_" + code);
        permission.setDescription("RBAC权限测试");
        permission.setModule("rbac-test");
        permission.setSourceType(PermissionSourceType.CUSTOM);
        permission.setSourceId("custom");
        permission.setStatus(PermissionStatus.ACTIVE);
        permission.setSortOrder(0);
        permission.setCreateTime(now);
        permission.setUpdateTime(now);
        permission.setDeleted(false);

        assertEquals(1, permissionMapper.insert(permission));

        return permission.getId();
    }

    /**
     * 绑定用户角色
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
     * 绑定角色权限
     */
    private void bindRolePermission(
            Long roleId,
            Long permissionId,
            Long operatorId
    ) {

        RolePermission relation = new RolePermission();

        relation.setId(snowflake.nextId());
        relation.setRoleId(roleId);
        relation.setPermissionId(permissionId);
        relation.setCreateBy(operatorId);
        relation.setCreateTime(OffsetDateTime.now());

        assertEquals(1, rolePermissionMapper.insert(relation));
    }

    /**
     * 查询已经初始化的系统权限
     */
    private Long getPermissionId(String code) {

        Permission permission = permissionMapper.selectOne(
                new LambdaQueryWrapper<Permission>()
                        .eq(Permission::getCode, code)
                        .eq(Permission::getStatus, PermissionStatus.ACTIVE)
        );

        assertNotNull(permission, "系统权限不存在或未启用：" + code);

        return permission.getId();
    }

    /**
     * 创建具有指定权限的真实登录用户
     *
     * 通过真实 SecurityUserDetailsService 加载权限，
     * 再创建真实 Redis 登录会话。
     */
    private TestIdentity createIdentity(String... permissionCodes) {

        Long userId = createUser();

        Long roleId = null;

        Map<String, Long> permissionIds = new HashMap<>();

        if (permissionCodes.length > 0) {

            roleId = createRole();

            bindUserRole(userId, roleId);

            for (String code : permissionCodes) {

//                Long permissionId = createPermission(code);
                Long permissionId = getPermissionId(code);

                permissionIds.put(code, permissionId);

                bindRolePermission(
                        roleId,
                        permissionId,
                        userId
                );
            }
        }

        User user = userService.getById(userId);

        assertNotNull(user);

        SecurityUser securityUser = (SecurityUser)
                securityUserDetailsService.loadUserByUsername(
                        user.getUsername()
                );

        Set<String> loadedAuthorities = securityUser.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .collect(java.util.stream.Collectors.toSet());

        assertTrue(
                loadedAuthorities.containsAll(
                        Arrays.asList(permissionCodes)
                ),
                "SecurityUser 没有正确加载数据库权限，实际权限：" + loadedAuthorities
        );

        LoginVo loginVo = loginSessionService.create(
                securityUser,
                "rbac-security-test",
                "127.0.0.1"
        );

        LoginSession session = loginSessionService.findByToken(
                loginVo.getAccessToken()
        );

        assertNotNull(session);

        sessionIds.add(session.sessionId());

        return new TestIdentity(
                userId,
                roleId,
                permissionIds,
                loginVo.getAccessToken()
        );
    }

    /**
     * 获取认证版本
     */
    private Long getAuthVersion(Long userId) {

        User user = userService.getById(userId);

        assertNotNull(user);

        return user.getAuthVersion();
    }

    /**
     * 携带真实 Token 发起 GET 请求
     */
    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
    authenticatedGet(String url, String token) {

        return get(url)
                .header("Authorization", "Bearer " + token);
    }

    private record TestIdentity(
            Long userId,
            Long roleId,
            Map<String, Long> permissionIds,
            String token
    ) {
    }

    // =====================================================
    // 认证测试
    // =====================================================

    /**
     * 未登录访问管理接口
     */
    @Test
    void testUnauthenticatedAccess() throws Exception {

        mockMvc.perform(get("/api/roles/1"))
                .andExpect(status().isUnauthorized());
    }

    /**
     * 已登录但没有任何权限
     */
    @Test
    void testAuthenticatedWithoutPermission() throws Exception {

        TestIdentity identity = createIdentity();

        mockMvc.perform(
                authenticatedGet(
                        "/api/roles/1",
                        identity.token()
                )
        ).andExpect(status().isForbidden());
    }

    // =====================================================
    // 角色管理权限测试
    // =====================================================

    /**
     * 拥有 role:query 可以查询角色
     */
    @Test
    void testRoleQueryPermission() throws Exception {

        TestIdentity identity = createIdentity("role:query");

        mockMvc.perform(
                authenticatedGet(
                        "/api/roles/" + identity.roleId(),
                        identity.token()
                )
        ).andExpect(status().isOk());
    }

    /**
     * role:create 不能代替 role:delete
     */
    @Test
    void testRoleCreateCannotDelete() throws Exception {

        TestIdentity identity = createIdentity("role:create");

        mockMvc.perform(
                post("/api/roles/{rid}/delete", identity.roleId())
                        .header(
                                "Authorization",
                                "Bearer " + identity.token()
                        )
        ).andExpect(status().isForbidden());
    }

    // =====================================================
    // 权限管理测试
    // =====================================================

    /**
     * 拥有 permission:query 可以查询权限
     */
    @Test
    void testPermissionQueryPermission() throws Exception {

        TestIdentity identity = createIdentity("permission:query");

        Long permissionId = identity.permissionIds()
                .get("permission:query");

        mockMvc.perform(
                authenticatedGet(
                        "/api/permissions/" + permissionId,
                        identity.token()
                )
        ).andExpect(status().isOk());
    }

    // =====================================================
    // 用户角色关联测试
    // =====================================================

    /**
     * 拥有 user:role:query 可以查询用户角色
     */
    @Test
    void testUserRoleQueryPermission() throws Exception {

        TestIdentity identity = createIdentity("user:role:query");

        mockMvc.perform(
                authenticatedGet(
                        "/api/users/" + identity.userId() + "/roles",
                        identity.token()
                )
        ).andExpect(status().isOk());
    }

    /**
     * 拥有 user:role:assign 可以分配角色
     */
    @Test
    void testUserRoleAssignPermission() throws Exception {

        TestIdentity operator = createIdentity("user:role:assign");

        // 创建目标用户和待分配角色
        TestIdentity target = createIdentity();

        Long roleId = createRole();

        Long oldVersion = getAuthVersion(target.userId());

        mockMvc.perform(
                post("/api/users/{uid}/roles", target.userId())
                        .header(
                                "Authorization",
                                "Bearer " + operator.token()
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "roleIds": [%d]
                                }
                                """.formatted(roleId))
        ).andExpect(status().is2xxSuccessful());

        // 验证关联已经创建
        assertEquals(
                1L,
                userRoleMapper.selectCount(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, target.userId())
                                .eq(UserRole::getRoleId, roleId)
                )
        );

        // 验证目标用户认证版本增加
        assertEquals(
                oldVersion + 1,
                getAuthVersion(target.userId())
        );

        // 验证旧 Token 已失效
        mockMvc.perform(
                authenticatedGet(
                        "/api/roles/" + roleId,
                        target.token()
                )
        ).andExpect(status().isUnauthorized());
    }

    // =====================================================
    // 角色权限关联测试
    // =====================================================

    /**
     * 拥有 role:permission:query 可以查询角色权限
     */
    @Test
    void testRolePermissionQueryPermission() throws Exception {

        TestIdentity identity = createIdentity(
                "role:permission:query"
        );

        mockMvc.perform(
                authenticatedGet(
                        "/api/roles/" + identity.roleId() + "/permissions",
                        identity.token()
                )
        ).andExpect(status().isOk());
    }

    /**
     * 拥有 role:permission:assign 可以分配权限
     */
    @Test
    void testRolePermissionAssignPermission() throws Exception {

        TestIdentity operator = createIdentity(
                "role:permission:assign"
        );

        Long targetRoleId = createRole();

        Long permissionId = createPermission("test_assign");

        mockMvc.perform(
                post("/api/roles/{rid}/permissions", targetRoleId)
                        .header(
                                "Authorization",
                                "Bearer " + operator.token()
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "permissionIds": [%d]
                                }
                                """.formatted(permissionId))
        ).andExpect(status().is2xxSuccessful());

        // 验证角色权限关联创建成功
        assertEquals(
                1L,
                rolePermissionMapper.selectCount(
                        new LambdaQueryWrapper<RolePermission>()
                                .eq(RolePermission::getRoleId, targetRoleId)
                                .eq(RolePermission::getPermissionId, permissionId)
                )
        );
    }
}