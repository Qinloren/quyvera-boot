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
import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionCreateDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionPageQueryDto;
import com.zeeyeh.quyvera.model.dto.permission.PermissionUpdateDto;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.PermissionVo;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.service.PermissionService;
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
 * @date 2027/1/1 12:21
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class PermissionTests {

    @MockitoBean
    private PluginRuntime pluginRuntime;

    @MockitoBean
    private BufferedPluginLogSink bufferedPluginLogSink;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private UserService userService;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private Snowflake snowflake;

    private String testPrefix;

    /**
     * 符合权限编码数据库约束的小写前缀
     */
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
     * 构建权限创建参数
     */
    private PermissionCreateDto buildCreateDto(
            String suffix,
            Integer sortOrder
    ) {
        return PermissionCreateDto.builder()
                .code(permissionCodePrefix + ":" + suffix.toLowerCase(Locale.ROOT))
                .name(testPrefix + "_" + suffix)
                .description("测试权限描述")
                .module("test")
                .sortOrder(sortOrder)
                .build();
    }

    /**
     * 创建自定义权限
     */
    private PermissionVo createPermission(
            String suffix,
            Integer sortOrder
    ) {
        PermissionVo permission = permissionService.createPermission(
                buildCreateDto(suffix, sortOrder)
        );

        assertNotNull(permission);
        assertNotNull(permission.getId());

        return permission;
    }

    /**
     * 直接插入系统或插件权限
     *
     * 用于测试普通管理员接口的来源保护。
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
        permission.setDescription("测试外部权限");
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
        role.setDescription("权限测试角色");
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
                Math.floorMod(
                        snowflake.nextId(),
                        1_000_000_000L
                )
        );

        UserCreateDto dto = UserCreateDto.builder()
                .username("perm_" + uuid.substring(0, 12))
                .password("Test123456")
                .email("perm_" + uuid + "@example.com")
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
        UserRole userRole = new UserRole();

        userRole.setId(snowflake.nextId());
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateBy(userId);
        userRole.setCreateTime(OffsetDateTime.now());

        assertEquals(1, userRoleMapper.insert(userRole));
    }

    /**
     * 创建角色权限关联
     */
    private void bindRolePermission(
            Long roleId,
            Long permissionId,
            Long createBy
    ) {
        RolePermission rolePermission = new RolePermission();

        rolePermission.setId(snowflake.nextId());
        rolePermission.setRoleId(roleId);
        rolePermission.setPermissionId(permissionId);
        rolePermission.setCreateBy(createBy);
        rolePermission.setCreateTime(OffsetDateTime.now());

        assertEquals(
                1,
                rolePermissionMapper.insert(rolePermission)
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

        assertEquals(
                errorCode.getCode(),
                exception.getCode()
        );
    }

    // ==================== 创建权限测试 ====================

    /**
     * 测试正常创建自定义权限
     */
    @Test
    void testCreatePermission() {
        PermissionVo permission = createPermission("CREATE", 10);

        assertEquals(
                permissionCodePrefix + ":create",
                permission.getCode()
        );

        assertEquals(
                testPrefix + "_CREATE",
                permission.getName()
        );

        assertEquals("测试权限描述", permission.getDescription());
        assertEquals("test", permission.getModule());
        assertEquals(PermissionSourceType.CUSTOM, permission.getSourceType());
        assertEquals("custom", permission.getSourceId());
        assertEquals(PermissionStatus.ACTIVE, permission.getStatus());
        assertEquals(10, permission.getSortOrder());
        assertFalse(permission.getDeleted());

        assertNotNull(permission.getCreateTime());
        assertNotNull(permission.getUpdateTime());

        assertTrue(
                permissionService.existByCode(permission.getCode())
        );

        assertTrue(
                permissionService.isPermissionEnabled(permission.getId())
        );
    }

    /**
     * 测试重复权限编码
     */
    @Test
    void testCreateDuplicatePermission() {
        PermissionCreateDto dto = buildCreateDto("DUPLICATE", 0);

        permissionService.createPermission(dto);

        assertBusinessException(
                ErrorCode.PERMISSION_CODE_ALREADY_EXIST,
                () -> permissionService.createPermission(dto)
        );
    }

    // ==================== 修改权限测试 ====================

    /**
     * 测试完整修改权限
     */
    @Test
    void testUpdatePermission() {
        PermissionVo permission = createPermission("UPDATE", 10);

        PermissionUpdateDto dto = PermissionUpdateDto.builder()
                .name("修改后的权限名称")
                .description("修改后的权限描述")
                .module("article")
                .sortOrder(20)
                .build();

        PermissionVo updated = permissionService.updatePermission(
                permission.getId(),
                dto
        );

        assertEquals(permission.getId(), updated.getId());
        assertEquals(permission.getCode(), updated.getCode());

        assertEquals("修改后的权限名称", updated.getName());
        assertEquals("修改后的权限描述", updated.getDescription());
        assertEquals("article", updated.getModule());
        assertEquals(20, updated.getSortOrder());

        assertEquals(permission.getSourceType(), updated.getSourceType());
        assertEquals(permission.getSourceId(), updated.getSourceId());
        assertEquals(permission.getStatus(), updated.getStatus());
    }

    /**
     * 测试部分字段更新
     */
    @Test
    void testUpdatePartialPermission() {
        PermissionVo permission = createPermission("PARTIAL", 10);

        PermissionVo updated = permissionService.updatePermission(
                permission.getId(),
                PermissionUpdateDto.builder()
                        .name("部分修改后的名称")
                        .build()
        );

        assertEquals("部分修改后的名称", updated.getName());
        assertEquals(permission.getDescription(), updated.getDescription());
        assertEquals(permission.getModule(), updated.getModule());
        assertEquals(permission.getSortOrder(), updated.getSortOrder());
        assertEquals(permission.getCode(), updated.getCode());
    }

    /**
     * 测试清空权限描述
     */
    @Test
    void testClearPermissionDescription() {
        PermissionVo permission = createPermission("CLEAR_DESCRIPTION", 0);

        PermissionVo updated = permissionService.updatePermission(
                permission.getId(),
                PermissionUpdateDto.builder()
                        .description("")
                        .build()
        );

        assertEquals("", updated.getDescription());
    }

    /**
     * 测试无变化更新
     */
    @Test
    void testUpdatePermissionWithoutChanges() {
        PermissionVo permission = createPermission("NO_CHANGES", 10);

        // 从数据库重新读取，避免 Java 与 PostgreSQL 时间精度差异
        PermissionVo original = permissionService.getPermission(
                permission.getId()
        );

        PermissionVo updated = permissionService.updatePermission(
                permission.getId(),
                PermissionUpdateDto.builder()
                        .name(original.getName())
                        .description(original.getDescription())
                        .module(original.getModule())
                        .sortOrder(original.getSortOrder())
                        .build()
        );

        // 验证业务字段没有发生变化
        assertEquals(original.getId(), updated.getId());
        assertEquals(original.getCode(), updated.getCode());
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getDescription(), updated.getDescription());
        assertEquals(original.getModule(), updated.getModule());
        assertEquals(original.getSourceType(), updated.getSourceType());
        assertEquals(original.getSourceId(), updated.getSourceId());
        assertEquals(original.getStatus(), updated.getStatus());
        assertEquals(original.getSortOrder(), updated.getSortOrder());
        assertEquals(original.getDeleted(), updated.getDeleted());

        // 验证时间没有发生变化
        assertTrue(
                original.getCreateTime().isEqual(updated.getCreateTime())
        );

        assertTrue(
                original.getUpdateTime().isEqual(updated.getUpdateTime())
        );
    }

    /**
     * 测试修改不存在的权限
     */
    @Test
    void testUpdateNonexistentPermission() {
        assertBusinessException(
                ErrorCode.PERMISSION_NOT_EXIST,
                () -> permissionService.updatePermission(
                        -1L,
                        PermissionUpdateDto.builder()
                                .name("不存在的权限")
                                .build()
                )
        );
    }

    // ==================== 权限来源保护测试 ====================

    /**
     * 测试禁止修改系统权限
     */
    @Test
    void testUpdateSystemPermissionForbidden() {
        Long permissionId = createExternalPermission(
                "SYSTEM_UPDATE",
                PermissionSourceType.SYSTEM
        );

        assertBusinessException(
                ErrorCode.PERMISSION_SOURCE_OPERATION_FORBIDDEN,
                () -> permissionService.updatePermission(
                        permissionId,
                        PermissionUpdateDto.builder()
                                .name("非法修改")
                                .build()
                )
        );
    }

    /**
     * 测试禁止删除插件权限
     */
    @Test
    void testDeletePluginPermissionForbidden() {
        Long permissionId = createExternalPermission(
                "PLUGIN_DELETE",
                PermissionSourceType.PLUGIN
        );

        assertBusinessException(
                ErrorCode.PERMISSION_SOURCE_OPERATION_FORBIDDEN,
                () -> permissionService.deletePermission(permissionId)
        );
    }

    /**
     * 测试禁止禁用系统权限
     */
    @Test
    void testDisableSystemPermissionForbidden() {
        Long permissionId = createExternalPermission(
                "SYSTEM_DISABLE",
                PermissionSourceType.SYSTEM
        );

        assertBusinessException(
                ErrorCode.PERMISSION_SOURCE_OPERATION_FORBIDDEN,
                () -> permissionService.disablePermission(permissionId)
        );
    }

    // ==================== 查询权限测试 ====================

    /**
     * 测试根据Id获取权限
     */
    @Test
    void testGetPermission() {
        PermissionVo permission = createPermission("GET_ID", 0);

        PermissionVo result = permissionService.getPermission(
                permission.getId()
        );

        assertEquals(permission.getId(), result.getId());
        assertEquals(permission.getCode(), result.getCode());
        assertEquals(permission.getName(), result.getName());
    }

    /**
     * 测试根据编码获取权限
     */
    @Test
    void testGetPermissionByCode() {
        PermissionVo permission = createPermission("GET_CODE", 0);

        PermissionVo result = permissionService.getPermissionByCode(
                permission.getCode()
        );

        assertEquals(permission.getId(), result.getId());

        assertEquals(
                permission.getId(),
                permissionService.requirePermissionId(permission.getCode())
        );
    }

    /**
     * 测试查询不存在的权限
     */
    @Test
    void testGetNonexistentPermission() {
        assertBusinessException(
                ErrorCode.PERMISSION_NOT_EXIST,
                () -> permissionService.getPermission(-1L)
        );
    }

    /**
     * 测试权限编码是否存在
     */
    @Test
    void testExistByCode() {
        PermissionVo permission = createPermission("EXISTS", 0);

        assertTrue(
                permissionService.existByCode(permission.getCode())
        );

        assertFalse(
                permissionService.existByCode(permissionCodePrefix + ":missing")
        );

        assertFalse(permissionService.existByCode(""));
        assertFalse(permissionService.existByCode(null));
    }

    /**
     * 测试批量查询权限
     */
    @Test
    void testListPermissions() {
        PermissionVo first = createPermission("LIST_FIRST", 20);
        PermissionVo second = createPermission("LIST_SECOND", 10);

        List<PermissionVo> permissions = permissionService.listPermissions(
                List.of(
                        first.getId(),
                        second.getId(),
                        first.getId(),
                        -1L
                )
        );

        assertEquals(2, permissions.size());

        // 默认按照 sortOrder 升序
        assertEquals(second.getId(), permissions.get(0).getId());
        assertEquals(first.getId(), permissions.get(1).getId());

        assertTrue(permissionService.listPermissions(List.of()).isEmpty());
        assertTrue(permissionService.listPermissions(null).isEmpty());

        assertTrue(
                permissionService.listPermissions(
                        java.util.Arrays.asList(null, null)
                ).isEmpty()
        );
    }

    /**
     * 测试根据来源查询权限
     */
    @Test
    void testListBySource() {
        PermissionVo custom = createPermission("SOURCE_CUSTOM", 0);

        Long pluginId = createExternalPermission(
                "SOURCE_PLUGIN",
                PermissionSourceType.PLUGIN
        );

        Long systemId = createExternalPermission(
                "SOURCE_SYSTEM",
                PermissionSourceType.SYSTEM
        );

        List<PermissionVo> customPermissions =
                permissionService.listBySource(
                        PermissionSourceType.CUSTOM,
                        "custom"
                );

        List<PermissionVo> pluginPermissions =
                permissionService.listBySource(
                        PermissionSourceType.PLUGIN,
                        "test-plugin"
                );

        List<PermissionVo> systemPermissions =
                permissionService.listBySource(
                        PermissionSourceType.SYSTEM,
                        "system"
                );

        assertTrue(
                customPermissions.stream()
                        .anyMatch(p -> p.getId().equals(custom.getId()))
        );

        assertTrue(
                pluginPermissions.stream()
                        .anyMatch(p -> p.getId().equals(pluginId))
        );

        assertTrue(
                systemPermissions.stream()
                        .anyMatch(p -> p.getId().equals(systemId))
        );

        assertTrue(
                permissionService.listBySource(null, "custom").isEmpty()
        );

        assertTrue(
                permissionService.listBySource(
                        PermissionSourceType.CUSTOM,
                        null
                ).isEmpty()
        );
    }

    /**
     * 测试权限是否启用
     */
    @Test
    void testIsPermissionEnabled() {
        PermissionVo permission = createPermission("IS_ENABLED", 0);

        assertTrue(
                permissionService.isPermissionEnabled(permission.getId())
        );

        assertFalse(permissionService.isPermissionEnabled(-1L));
        assertFalse(permissionService.isPermissionEnabled(null));
    }

    // ==================== 分页查询测试 ====================

    /**
     * 测试权限分页及条件筛选
     */
    @Test
    void testPageQuery() {
        PermissionVo first = createPermission("PAGE_FIRST", 10);
        createPermission("PAGE_SECOND", 20);

        PermissionPageQueryDto dto = PermissionPageQueryDto.builder()
                .name(testPrefix)
                .module("test")
                .sourceType(PermissionSourceType.CUSTOM)
                .sourceId("custom")
                .status(PermissionStatus.ACTIVE)
                .pageNumber(1)
                .pageSize(1)
                .sort("sortOrder")
                .order("asc")
                .build();

        PageResult<PermissionVo> result =
                permissionService.pageQuery(dto);

        assertEquals(2L, result.getTotal());
        assertEquals(2L, result.getPages());
        assertEquals(1L, result.getNumber());
        assertEquals(1L, result.getSize());

        assertEquals(1, result.getResults().size());

        assertEquals(
                first.getId(),
                result.getResults().getFirst().getId()
        );

        assertTrue(result.isFirst());
        assertFalse(result.isLast());
        assertTrue(result.isNext());
        assertFalse(result.isPrevious());

        dto.setPageNumber(2);

        PageResult<PermissionVo> secondPage =
                permissionService.pageQuery(dto);

        assertEquals(1, secondPage.getResults().size());
        assertTrue(secondPage.isLast());
        assertTrue(secondPage.isPrevious());
        assertFalse(secondPage.isNext());
    }

    /**
     * 测试权限分页排序
     */
    @Test
    void testPageQuerySort() {
        PermissionVo first = createPermission("SORT_FIRST", 10);
        PermissionVo second = createPermission("SORT_SECOND", 20);
        PermissionVo third = createPermission("SORT_THIRD", 30);

        PermissionPageQueryDto dto = PermissionPageQueryDto.builder()
                .name(testPrefix)
                .sort("sortOrder")
                .order("desc")
                .pageNumber(1)
                .pageSize(10)
                .build();

        PageResult<PermissionVo> result =
                permissionService.pageQuery(dto);

        assertEquals(3L, result.getTotal());

        assertEquals(
                List.of(
                        third.getId(),
                        second.getId(),
                        first.getId()
                ),
                result.getResults()
                        .stream()
                        .map(PermissionVo::getId)
                        .toList()
        );
    }

    /**
     * 测试权限创建时间范围查询
     */
    @Test
    void testPageQueryTimeRange() {
        PermissionVo permission = createPermission("TIME_RANGE", 0);

        TimeRangeDto timeRange = new TimeRangeDto();

        timeRange.setStartTime(
                permission.getCreateTime().minusMinutes(1)
        );

        timeRange.setEndTime(
                permission.getCreateTime().plusMinutes(1)
        );

        PermissionPageQueryDto dto = PermissionPageQueryDto.builder()
                .name(testPrefix)
                .createTime(timeRange)
                .pageNumber(1)
                .pageSize(10)
                .build();

        PageResult<PermissionVo> result =
                permissionService.pageQuery(dto);

        assertEquals(1L, result.getTotal());

        assertEquals(
                permission.getId(),
                result.getResults().getFirst().getId()
        );

        // 查询不包含权限创建时间的范围
        timeRange.setStartTime(
                permission.getCreateTime().plusDays(1)
        );

        timeRange.setEndTime(
                permission.getCreateTime().plusDays(2)
        );

        PageResult<PermissionVo> emptyResult =
                permissionService.pageQuery(dto);

        assertEquals(0L, emptyResult.getTotal());
        assertTrue(emptyResult.getResults().isEmpty());
    }

    /**
     * 测试查询已启用权限
     */
    @Test
    void testPageQueryEnabled() {
        PermissionVo enabled = createPermission("ENABLED", 10);
        PermissionVo disabled = createPermission("DISABLED", 20);

        permissionService.disablePermission(disabled.getId());

        PermissionEnabledPageQueryDto dto =
                PermissionEnabledPageQueryDto.builder()
                        .name(testPrefix)
                        .module("test")
                        .sourceType(PermissionSourceType.CUSTOM)
                        .sourceId("custom")
                        .pageNumber(1)
                        .pageSize(10)
                        .build();

        PageResult<PermissionVo> result =
                permissionService.pageQueryEnabled(dto);

        assertEquals(1L, result.getTotal());

        assertEquals(
                enabled.getId(),
                result.getResults().getFirst().getId()
        );

        assertEquals(
                PermissionStatus.ACTIVE,
                result.getResults().getFirst().getStatus()
        );
    }

    // ==================== 权限状态测试 ====================

    /**
     * 测试启用及禁用权限
     */
    @Test
    void testEnableAndDisablePermission() {
        PermissionVo permission = createPermission("STATUS", 0);

        assertTrue(
                permissionService.isPermissionEnabled(permission.getId())
        );

        permissionService.disablePermission(permission.getId());

        assertFalse(
                permissionService.isPermissionEnabled(permission.getId())
        );

        assertEquals(
                PermissionStatus.DISABLED,
                permissionService.getPermission(permission.getId()).getStatus()
        );

        permissionService.enablePermission(permission.getId());

        assertTrue(
                permissionService.isPermissionEnabled(permission.getId())
        );

        assertEquals(
                PermissionStatus.ACTIVE,
                permissionService.getPermission(permission.getId()).getStatus()
        );
    }

    /**
     * 测试权限状态幂等性及认证版本更新
     *
     * 一个用户拥有多个包含相同权限的角色，
     * 状态变更时认证版本仍然只增加一次。
     */
    @Test
    void testPermissionStatusAuthVersion() {
        PermissionVo permission = createPermission("AUTH_STATUS", 0);

        Long userId = createUser();
        Long unrelatedUserId = createUser();

        Long firstRoleId = createRole("AUTH_FIRST");
        Long secondRoleId = createRole("AUTH_SECOND");

        bindUserRole(userId, firstRoleId);
        bindUserRole(userId, secondRoleId);

        bindRolePermission(
                firstRoleId,
                permission.getId(),
                userId
        );

        bindRolePermission(
                secondRoleId,
                permission.getId(),
                userId
        );

        long version = getAuthVersion(userId);
        long unrelatedVersion = getAuthVersion(unrelatedUserId);

        // 第一次禁用
        permissionService.disablePermission(permission.getId());

        assertEquals(version + 1, getAuthVersion(userId));
        assertEquals(
                unrelatedVersion,
                getAuthVersion(unrelatedUserId)
        );

        // 重复禁用不应该增加认证版本
        permissionService.disablePermission(permission.getId());

        assertEquals(version + 1, getAuthVersion(userId));

        // 第一次启用
        permissionService.enablePermission(permission.getId());

        assertEquals(version + 2, getAuthVersion(userId));

        // 重复启用不应该增加认证版本
        permissionService.enablePermission(permission.getId());

        assertEquals(version + 2, getAuthVersion(userId));

        assertEquals(
                unrelatedVersion,
                getAuthVersion(unrelatedUserId)
        );
    }

    // ==================== 删除权限测试 ====================

    /**
     * 测试正常删除权限及清理关联
     */
    @Test
    void testDeletePermissionWithRelations() {
        PermissionVo permission = createPermission("DELETE_RELATIONS", 0);

        Long userId = createUser();
        Long roleId = createRole("DELETE_RELATIONS");

        bindUserRole(userId, roleId);

        bindRolePermission(
                roleId,
                permission.getId(),
                userId
        );

        long version = getAuthVersion(userId);

        permissionService.deletePermission(permission.getId());

        // 权限已逻辑删除
        assertNull(permissionService.getById(permission.getId()));

        assertFalse(
                permissionService.existByCode(permission.getCode())
        );

        // 角色权限关联已清理
        assertEquals(
                0L,
                rolePermissionMapper.selectCount(
                        new LambdaQueryWrapper<RolePermission>()
                                .eq(
                                        RolePermission::getPermissionId,
                                        permission.getId()
                                )
                )
        );

        // 用户角色关联不能被删除
        assertEquals(
                1L,
                userRoleMapper.selectCount(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(
                                        UserRole::getUserId,
                                        userId
                                )
                                .eq(
                                        UserRole::getRoleId,
                                        roleId
                                )
                )
        );

        // 用户本身没有被删除
        assertNotNull(userService.getById(userId));

        // 用户认证版本增加1
        assertEquals(version + 1, getAuthVersion(userId));

        assertBusinessException(
                ErrorCode.PERMISSION_NOT_EXIST,
                () -> permissionService.getPermission(permission.getId())
        );
    }

    /**
     * 测试禁止删除系统权限
     */
    @Test
    void testDeleteSystemPermissionForbidden() {
        Long permissionId = createExternalPermission(
                "SYSTEM_DELETE",
                PermissionSourceType.SYSTEM
        );

        assertBusinessException(
                ErrorCode.PERMISSION_SOURCE_OPERATION_FORBIDDEN,
                () -> permissionService.deletePermission(permissionId)
        );
    }

    /**
     * 测试删除不存在的权限
     */
    @Test
    void testDeleteNonexistentPermission() {
        assertBusinessException(
                ErrorCode.PERMISSION_NOT_EXIST,
                () -> permissionService.deletePermission(-1L)
        );
    }


    // ==================== 用户 RBAC 权限查询测试 ====================

    /**
     * 测试用户没有角色时返回空权限集合
     */
    @Test
    void testListEnabledPermissionCodesWithoutRoles() {
        Long userId = createUser();

        assertTrue(
                permissionService.listEnabledPermissionCodesByUserId(userId)
                        .isEmpty()
        );

        assertTrue(
                permissionService.listEnabledPermissionCodesByUserId(null)
                        .isEmpty()
        );
    }

    /**
     * 测试多角色权限合并及重复权限去重
     */
    @Test
    void testListEnabledPermissionCodesMergeMultipleRoles() {
        Long userId = createUser();

        Long firstRoleId = createRole("MERGE_FIRST");
        Long secondRoleId = createRole("MERGE_SECOND");

        PermissionVo first = createPermission("MERGE_FIRST", 10);
        PermissionVo second = createPermission("MERGE_SECOND", 20);

        bindUserRole(userId, firstRoleId);
        bindUserRole(userId, secondRoleId);

        // 两个角色都拥有第一个权限
        bindRolePermission(firstRoleId, first.getId(), userId);
        bindRolePermission(secondRoleId, first.getId(), userId);

        // 第二个角色额外拥有第二个权限
        bindRolePermission(secondRoleId, second.getId(), userId);

        List<String> codes =
                permissionService.listEnabledPermissionCodesByUserId(userId);

        assertEquals(
                List.of(first.getCode(), second.getCode()),
                codes
        );
    }

    /**
     * 测试禁用角色的权限不会被加载
     */
    @Test
    void testListEnabledPermissionCodesExcludeDisabledRole() {
        Long userId = createUser();

        Long activeRoleId = createRole("ACTIVE_ROLE");
        Long disabledRoleId = createRole("DISABLED_ROLE");

        PermissionVo active = createPermission("ROLE_ACTIVE_PERMISSION", 10);
        PermissionVo disabled = createPermission("ROLE_DISABLED_PERMISSION", 20);

        bindUserRole(userId, activeRoleId);
        bindUserRole(userId, disabledRoleId);

        bindRolePermission(activeRoleId, active.getId(), userId);
        bindRolePermission(disabledRoleId, disabled.getId(), userId);

        // 禁用第二个角色
        Role role = roleMapper.selectById(disabledRoleId);
        role.setStatus(RoleStatus.DISABLED);

        assertEquals(1, roleMapper.updateById(role));

        List<String> codes =
                permissionService.listEnabledPermissionCodesByUserId(userId);

        assertEquals(List.of(active.getCode()), codes);
    }

    /**
     * 测试禁用权限不会被加载
     */
    @Test
    void testListEnabledPermissionCodesExcludeDisabledPermission() {
        Long userId = createUser();
        Long roleId = createRole("PERMISSION_STATUS");

        PermissionVo active = createPermission("PERMISSION_ACTIVE", 10);
        PermissionVo disabled = createPermission("PERMISSION_DISABLED", 20);

        bindUserRole(userId, roleId);

        bindRolePermission(roleId, active.getId(), userId);
        bindRolePermission(roleId, disabled.getId(), userId);

        // 禁用第二个权限
        permissionService.disablePermission(disabled.getId());

        List<String> codes =
                permissionService.listEnabledPermissionCodesByUserId(userId);

        assertEquals(List.of(active.getCode()), codes);
    }

    /**
     * 测试逻辑删除的角色和权限不会被加载
     */
    @Test
    void testListEnabledPermissionCodesExcludeDeletedRecords() {
        Long userId = createUser();

        Long deletedRoleId = createRole("DELETED_ROLE");
        Long activeRoleId = createRole("ACTIVE_ROLE");

        PermissionVo deleted = createPermission("DELETED_PERMISSION", 10);

        bindUserRole(userId, deletedRoleId);
        bindUserRole(userId, activeRoleId);

        bindRolePermission(deletedRoleId, deleted.getId(), userId);
        bindRolePermission(activeRoleId, deleted.getId(), userId);

        // 逻辑删除角色
        assertEquals(1, roleMapper.deleteById(deletedRoleId));

        // 逻辑删除权限
        assertEquals(1, permissionMapper.deleteById(deleted.getId()));

        List<String> codes =
                permissionService.listEnabledPermissionCodesByUserId(userId);

        assertTrue(codes.isEmpty());
    }

    /**
     * 测试插件来源的权限可以正常加载
     */
    @Test
    void testListEnabledPermissionCodesIncludePluginPermission() {
        Long userId = createUser();
        Long roleId = createRole("PLUGIN_PERMISSION");

        Long pluginPermissionId = createExternalPermission(
                "PLUGIN_GRANTED",
                PermissionSourceType.PLUGIN
        );

        bindUserRole(userId, roleId);

        bindRolePermission(
                roleId,
                pluginPermissionId,
                userId
        );

        Permission pluginPermission =
                permissionMapper.selectById(pluginPermissionId);

        assertNotNull(pluginPermission);

        List<String> codes =
                permissionService.listEnabledPermissionCodesByUserId(userId);

        assertEquals(
                List.of(pluginPermission.getCode()),
                codes
        );
    }
}
