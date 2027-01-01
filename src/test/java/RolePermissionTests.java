import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.dto.auth.UserCreateDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionCreateDto;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.service.PermissionService;
import com.zeeyeh.quyvera.service.RolePermissionService;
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
 * @date 2027/1/1 15:09
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class RolePermissionTests {

    @MockitoBean
    private PluginRuntime pluginRuntime;

    @MockitoBean
    private BufferedPluginLogSink bufferedPluginLogSink;

    @Autowired
    private RolePermissionService rolePermissionService;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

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
        permissionCodePrefix = ("test_" + uuid).toLowerCase(Locale.ROOT);
    }

    // ==================== 公共工具方法 ====================

    /**
     * 创建自定义权限
     */
    private PermissionVo createPermission(String suffix, Integer sortOrder) {
        PermissionCreateDto dto = PermissionCreateDto.builder()
                .code(permissionCodePrefix + ":" + suffix.toLowerCase(Locale.ROOT))
                .name(testPrefix + "_" + suffix)
                .description("角色权限测试权限")
                .module("test")
                .sortOrder(sortOrder)
                .build();

        return permissionService.createPermission(dto);
    }

    /**
     * 创建系统或插件权限
     */
    private Long createExternalPermission(
            String suffix,
            PermissionSourceType sourceType
    ) {
        Permission permission = new Permission();

        OffsetDateTime now = OffsetDateTime.now();

        permission.setId(snowflake.nextId());
        permission.setCode(permissionCodePrefix + ":" + suffix.toLowerCase(Locale.ROOT));
        permission.setName(testPrefix + "_" + suffix);
        permission.setDescription("外部权限测试");
        permission.setModule("test");
        permission.setSourceType(sourceType);
        permission.setSourceId(
                sourceType == PermissionSourceType.PLUGIN
                        ? "test-plugin"
                        : "system"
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
     * 创建测试角色
     */
    private Long createRole(String suffix) {
        Role role = new Role();

        OffsetDateTime now = OffsetDateTime.now();

        role.setId(snowflake.nextId());
        role.setCode(testPrefix + "_ROLE_" + suffix);
        role.setName("测试角色_" + suffix);
        role.setDescription("角色权限关联测试");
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
     * 创建测试用户
     */
    private Long createUser() {
        String uuid = UUID.randomUUID()
                .toString()
                .replace("-", "");

        String phone = "13" + String.format(
                Locale.ROOT,
                "%09d",
                Math.floorMod(snowflake.nextId(), 1_000_000_000L)
        );

        UserCreateDto dto = UserCreateDto.builder()
                .username("rp_" + uuid.substring(0, 12))
                .password("Test123456")
                .email("rp_" + uuid + "@example.com")
                .phone(phone)
                .status(UserStatus.NORMAL)
                .build();

        Long userId = userService.createUser(dto).getId();

        assertNotNull(userId);

        return userId;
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
     * 获取角色权限关联数量
     */
    private long countRelations(Long roleId) {
        return rolePermissionMapper.selectCount(
                new LambdaQueryWrapper<RolePermission>()
                        .eq(RolePermission::getRoleId, roleId)
        );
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

        assertEquals(errorCode.getCode(), exception.getCode());
    }

    // ==================== 查询测试 ====================

    /**
     * 测试查询角色拥有的权限
     */
    @Test
    void testListRolePermissions() {
        Long roleId = createRole("LIST");

        PermissionVo first = createPermission("LIST_FIRST", 20);
        PermissionVo second = createPermission("LIST_SECOND", 10);

        bindRolePermission(roleId, first.getId(), 1L);
        bindRolePermission(roleId, second.getId(), 1L);

        List<PermissionVo> permissions =
                rolePermissionService.listRolePermissions(roleId);

        assertEquals(2, permissions.size());

        // 按照 PermissionService 的排序规则返回
        assertEquals(second.getId(), permissions.get(0).getId());
        assertEquals(first.getId(), permissions.get(1).getId());
    }

    /**
     * 测试查询没有权限的角色
     */
    @Test
    void testListEmptyRolePermissions() {
        Long roleId = createRole("EMPTY");

        assertTrue(
                rolePermissionService.listRolePermissions(roleId).isEmpty()
        );
    }

    /**
     * 测试查询不存在的角色
     */
    @Test
    void testListPermissionsOfNonexistentRole() {
        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> rolePermissionService.listRolePermissions(-1L)
        );
    }

    // ==================== 分配测试 ====================

    /**
     * 测试批量分配权限
     */
    @Test
    void testAssignPermissions() {
        Long roleId = createRole("ASSIGN");
        Long operatorId = createUser();

        PermissionVo first = createPermission("ASSIGN_FIRST", 10);
        PermissionVo second = createPermission("ASSIGN_SECOND", 20);

        rolePermissionService.assignPermissions(
                roleId,
                List.of(first.getId(), second.getId()),
                operatorId
        );

        assertEquals(2, countRelations(roleId));

        List<PermissionVo> permissions =
                rolePermissionService.listRolePermissions(roleId);

        assertEquals(2, permissions.size());
    }

    /**
     * 测试重复分配权限
     */
    @Test
    void testAssignDuplicatePermissions() {
        Long roleId = createRole("DUPLICATE");
        Long operatorId = createUser();

        PermissionVo permission = createPermission("DUPLICATE", 0);

        rolePermissionService.assignPermissions(
                roleId,
                List.of(permission.getId()),
                operatorId
        );

        rolePermissionService.assignPermissions(
                roleId,
                List.of(permission.getId()),
                operatorId
        );

        assertEquals(1, countRelations(roleId));
    }

    /**
     * 测试批量分配中存在重复Id
     */
    @Test
    void testAssignPermissionsWithDuplicateIds() {
        Long roleId = createRole("DUPLICATE_IDS");
        Long operatorId = createUser();

        PermissionVo first = createPermission("DUPLICATE_IDS_FIRST", 0);
        PermissionVo second = createPermission("DUPLICATE_IDS_SECOND", 0);

        rolePermissionService.assignPermissions(
                roleId,
                List.of(
                        first.getId(),
                        first.getId(),
                        second.getId()
                ),
                operatorId
        );

        assertEquals(2, countRelations(roleId));
    }

    /**
     * 测试批量分配时存在不存在的权限
     *
     * 整个操作必须失败，不能留下部分关联。
     */
    @Test
    void testAssignNonexistentPermissionRollback() {
        Long roleId = createRole("INVALID_PERMISSION");
        Long operatorId = createUser();

        PermissionVo permission = createPermission("VALID_PERMISSION", 0);

        assertBusinessException(
                ErrorCode.PERMISSION_NOT_EXIST,
                () -> rolePermissionService.assignPermissions(
                        roleId,
                        List.of(permission.getId(), -1L),
                        operatorId
                )
        );

        assertEquals(0, countRelations(roleId));
    }

    /**
     * 测试禁止给禁用角色分配权限
     */
    @Test
    void testAssignPermissionToDisabledRole() {
        Long roleId = createRole("DISABLED");
        Long operatorId = createUser();

        PermissionVo permission = createPermission("DISABLED_ROLE", 0);

        Role role = roleMapper.selectById(roleId);
        role.setStatus(RoleStatus.DISABLED);
        assertEquals(1, roleMapper.updateById(role));

        assertBusinessException(
                ErrorCode.ROLE_PERMISSION_ROLE_DISABLED,
                () -> rolePermissionService.assignPermissions(
                        roleId,
                        List.of(permission.getId()),
                        operatorId
                )
        );

        assertEquals(0, countRelations(roleId));
    }

    /**
     * 测试禁止分配禁用权限
     */
    @Test
    void testAssignDisabledPermission() {
        Long roleId = createRole("DISABLED_PERMISSION");
        Long operatorId = createUser();

        PermissionVo permission = createPermission("DISABLED_PERMISSION", 0);

        Permission entity = permissionMapper.selectById(permission.getId());
        entity.setStatus(PermissionStatus.DISABLED);
        assertEquals(1, permissionMapper.updateById(entity));

        assertBusinessException(
                ErrorCode.ROLE_PERMISSION_PERMISSION_DISABLED,
                () -> rolePermissionService.assignPermissions(
                        roleId,
                        List.of(permission.getId()),
                        operatorId
                )
        );

        assertEquals(0, countRelations(roleId));
    }

    /**
     * 测试允许分配系统权限和插件权限
     */
    @Test
    void testAssignExternalPermissions() {
        Long roleId = createRole("EXTERNAL");
        Long operatorId = createUser();

        Long systemPermissionId = createExternalPermission(
                "SYSTEM",
                PermissionSourceType.SYSTEM
        );

        Long pluginPermissionId = createExternalPermission(
                "PLUGIN",
                PermissionSourceType.PLUGIN
        );

        rolePermissionService.assignPermissions(
                roleId,
                List.of(systemPermissionId, pluginPermissionId),
                operatorId
        );

        assertEquals(2, countRelations(roleId));
    }

    /**
     * 测试空权限集合
     */
    @Test
    void testAssignEmptyPermissions() {
        Long roleId = createRole("EMPTY_ASSIGN");

        rolePermissionService.assignPermissions(
                roleId,
                List.of(),
                null
        );

        rolePermissionService.assignPermissions(
                roleId,
                null,
                null
        );

        assertEquals(0, countRelations(roleId));
    }

    // ==================== 移除测试 ====================

    /**
     * 测试批量移除权限
     */
    @Test
    void testRemovePermissions() {
        Long roleId = createRole("REMOVE");
        Long operatorId = createUser();

        PermissionVo first = createPermission("REMOVE_FIRST", 0);
        PermissionVo second = createPermission("REMOVE_SECOND", 0);

        bindRolePermission(roleId, first.getId(), operatorId);
        bindRolePermission(roleId, second.getId(), operatorId);

        rolePermissionService.removePermissions(
                roleId,
                List.of(first.getId())
        );

        assertEquals(1, countRelations(roleId));

        List<PermissionVo> remaining =
                rolePermissionService.listRolePermissions(roleId);

        assertEquals(1, remaining.size());
        assertEquals(second.getId(), remaining.getFirst().getId());
    }

    /**
     * 测试重复移除权限
     */
    @Test
    void testRemovePermissionsRepeatedly() {
        Long roleId = createRole("REMOVE_REPEATED");
        Long operatorId = createUser();

        PermissionVo permission = createPermission("REMOVE_REPEATED", 0);

        bindRolePermission(roleId, permission.getId(), operatorId);

        rolePermissionService.removePermissions(
                roleId,
                List.of(permission.getId())
        );

        assertEquals(0, countRelations(roleId));

        // 再次移除不应该报错
        assertDoesNotThrow(
                () -> rolePermissionService.removePermissions(
                        roleId,
                        List.of(permission.getId())
                )
        );

        assertEquals(0, countRelations(roleId));
    }

    /**
     * 测试禁用角色仍然可以移除权限
     */
    @Test
    void testRemovePermissionsFromDisabledRole() {
        Long roleId = createRole("REMOVE_DISABLED");
        Long operatorId = createUser();

        PermissionVo permission = createPermission("REMOVE_DISABLED", 0);

        bindRolePermission(roleId, permission.getId(), operatorId);

        Role role = roleMapper.selectById(roleId);
        role.setStatus(RoleStatus.DISABLED);
        assertEquals(1, roleMapper.updateById(role));

        assertDoesNotThrow(
                () -> rolePermissionService.removePermissions(
                        roleId,
                        List.of(permission.getId())
                )
        );

        assertEquals(0, countRelations(roleId));
    }

    /**
     * 测试移除不存在的关联
     */
    @Test
    void testRemoveNonexistentRelation() {
        Long roleId = createRole("REMOVE_NONEXISTENT");
        PermissionVo permission = createPermission("REMOVE_NONEXISTENT", 0);

        assertDoesNotThrow(
                () -> rolePermissionService.removePermissions(
                        roleId,
                        List.of(permission.getId())
                )
        );

        assertEquals(0, countRelations(roleId));
    }

    /**
     * 测试空集合移除
     */
    @Test
    void testRemoveEmptyPermissions() {
        Long roleId = createRole("REMOVE_EMPTY");

        assertDoesNotThrow(
                () -> rolePermissionService.removePermissions(
                        roleId,
                        List.of()
                )
        );

        assertDoesNotThrow(
                () -> rolePermissionService.removePermissions(
                        roleId,
                        null
                )
        );
    }

    /**
     * 测试移除不存在角色的权限
     */
    @Test
    void testRemovePermissionsFromNonexistentRole() {
        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> rolePermissionService.removePermissions(
                        -1L,
                        List.of(1L)
                )
        );
    }

    // ==================== 认证版本测试 ====================

    /**
     * 测试角色权限变化时更新关联用户的认证版本
     */
    @Test
    void testAuthVersionChangesWhenPermissionsChanged() {
        Long roleId = createRole("AUTH_VERSION");

        Long userId = createUser();
        Long unrelatedUserId = createUser();

        bindUserRole(userId, roleId);

        PermissionVo first = createPermission("AUTH_FIRST", 0);
        PermissionVo second = createPermission("AUTH_SECOND", 0);

        long version = getAuthVersion(userId);
        long unrelatedVersion = getAuthVersion(unrelatedUserId);

        // 批量分配多个权限，只增加一次认证版本
        rolePermissionService.assignPermissions(
                roleId,
                List.of(first.getId(), second.getId()),
                userId
        );

        assertEquals(version + 1, getAuthVersion(userId));
        assertEquals(unrelatedVersion, getAuthVersion(unrelatedUserId));

        // 重复分配不改变认证版本
        rolePermissionService.assignPermissions(
                roleId,
                List.of(first.getId(), second.getId()),
                userId
        );

        assertEquals(version + 1, getAuthVersion(userId));

        // 实际移除一个权限，再增加一次认证版本
        rolePermissionService.removePermissions(
                roleId,
                List.of(first.getId())
        );

        assertEquals(version + 2, getAuthVersion(userId));
        assertEquals(unrelatedVersion, getAuthVersion(unrelatedUserId));

        // 重复移除不改变认证版本
        rolePermissionService.removePermissions(
                roleId,
                List.of(first.getId())
        );

        assertEquals(version + 2, getAuthVersion(userId));
    }

}