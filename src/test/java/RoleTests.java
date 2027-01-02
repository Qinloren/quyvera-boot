import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.Application;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.PermissionMapper;
import com.zeeyeh.quyvera.mapper.RolePermissionMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.dto.role.RoleCreateDto;
import com.zeeyeh.quyvera.model.dto.role.RoleEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RolePageQueryDto;
import com.zeeyeh.quyvera.model.dto.role.RoleUpdateDto;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.RoleVo;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.service.RoleService;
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
 * 角色模块测试
 *
 * @author Qinloren
 * @date 2027/01/01
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("dev")
@Transactional
public class RoleTests {

    @MockitoBean
    private PluginRuntime pluginRuntime;

    @MockitoBean
    private BufferedPluginLogSink bufferedPluginLogSink;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private Snowflake snowflake;

    private String testPrefix;

    @BeforeEach
    void setUp() {
        testPrefix = "TEST_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);
    }

    // ==================== 公共工具方法 ====================

    /**
     * 构建角色创建参数
     */
    private RoleCreateDto buildCreateDto(
            String suffix,
            Integer sortOrder
    ) {
        return RoleCreateDto.builder()
                .code(testPrefix + "_" + suffix)
                .name(testPrefix + "_" + suffix)
                .description("测试角色描述")
                .sortOrder(sortOrder)
                .build();
    }

    /**
     * 创建测试角色
     */
    private RoleVo createRole(
            String suffix,
            Integer sortOrder
    ) {
        RoleVo role = roleService.createRole(
                buildCreateDto(suffix, sortOrder)
        );

        assertNotNull(role);
        assertNotNull(role.getId());

        return role;
    }

    /**
     * 创建系统内置测试角色
     *
     * 普通创建方法不允许创建内置角色，
     * 因此这里直接通过 IService 插入测试数据。
     */
    private Long createBuiltinRole() {
        Role role = new Role();

        role.setId(snowflake.nextId());
        role.setCode(testPrefix + "_BUILTIN");
        role.setName("测试内置角色");
        role.setDescription("仅用于内置角色保护测试");
        role.setStatus(RoleStatus.ACTIVE);
        role.setBuiltin(true);
        role.setSortOrder(0);
        role.setCreateTime(OffsetDateTime.now());
        role.setUpdateTime(OffsetDateTime.now());
        role.setDeleted(false);

        assertTrue(roleService.save(role));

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
                .username("role_" + uuid.substring(0, 10))
                .password("Test123456")
                .email("role_" + uuid + "@example.com")
                .phone(phone)
                .status(UserStatus.NORMAL)
                .build();

        Long userId = userService.createUser(dto).getId();

        assertNotNull(userId);

        return userId;
    }

    /**
     * 创建测试权限
     */
    private Long createPermission() {
        Permission permission = new Permission();

        permission.setId(snowflake.nextId());
        permission.setCode(
                "custom:" + testPrefix.toLowerCase(Locale.ROOT)
                        + ":manage"
        );
        permission.setName("测试权限");
        permission.setDescription("仅用于角色关联测试");
        permission.setModule("test");
        permission.setSourceType(PermissionSourceType.CUSTOM);
        permission.setSourceId("custom");
        permission.setStatus(PermissionStatus.ACTIVE);
        permission.setSortOrder(0);
        permission.setCreateTime(OffsetDateTime.now());
        permission.setUpdateTime(OffsetDateTime.now());
        permission.setDeleted(false);

        assertEquals(1, permissionMapper.insert(permission));

        return permission.getId();
    }

    /**
     * 创建用户角色关联
     */
    private void bindUserRole(Long userId, Long roleId) {
        UserRole userRole = new UserRole();

        userRole.setId(snowflake.nextId());
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateBy(null);
        userRole.setCreateTime(OffsetDateTime.now());

        assertEquals(1, userRoleMapper.insert(userRole));
    }

    /**
     * 创建角色权限关联
     */
    private void bindRolePermission(
            Long roleId,
            Long permissionId
    ) {
        RolePermission rolePermission = new RolePermission();

        rolePermission.setId(snowflake.nextId());
        rolePermission.setRoleId(roleId);
        rolePermission.setPermissionId(permissionId);
        rolePermission.setCreateBy(null);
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

    // ==================== 创建角色测试 ====================

    /**
     * 测试正常创建角色
     */
    @Test
    void testCreateRole() {
        RoleVo role = createRole("CREATE", 10);

        assertEquals(
                testPrefix + "_CREATE",
                role.getCode()
        );

        assertEquals(
                testPrefix + "_CREATE",
                role.getName()
        );

        assertEquals("测试角色描述", role.getDescription());
        assertEquals(10, role.getSortOrder());
        assertEquals(RoleStatus.ACTIVE, role.getStatus());
        assertFalse(role.getBuiltin());
        assertFalse(role.getDeleted());

        assertNotNull(role.getCreateTime());
        assertNotNull(role.getUpdateTime());

        assertTrue(roleService.existByCode(role.getCode()));
        assertTrue(roleService.isRoleEnabled(role.getId()));
    }

    /**
     * 测试重复角色编码
     */
    @Test
    void testCreateDuplicateRole() {
        RoleCreateDto dto = buildCreateDto("DUPLICATE", 0);

        roleService.createRole(dto);

        assertBusinessException(
                ErrorCode.ROLE_CODE_ALREADY_EXIST,
                () -> roleService.createRole(dto)
        );
    }

    /**
     * 测试禁止使用系统保留角色编码
     */
    @Test
    void testCreateReservedRole() {
        RoleCreateDto dto = RoleCreateDto.builder()
                .code("SUPER_ADMIN")
                .name("测试超级管理员")
                .sortOrder(0)
                .build();

        assertBusinessException(
                ErrorCode.ROLE_CODE_RESERVED,
                () -> roleService.createRole(dto)
        );
    }

    /**
     * 测试逻辑删除后的角色编码不能重复使用
     */
    @Test
    void testCreateDeletedRoleCode() {
        RoleVo role = createRole("DELETED_CODE", 0);

        roleService.deleteRole(role.getId());

        // 普通查询不包含逻辑删除记录
        assertFalse(
                roleService.existByCode(role.getCode())
        );

        RoleCreateDto dto = buildCreateDto(
                "DELETED_CODE",
                0
        );

        // 数据库唯一约束仍然生效
        assertBusinessException(
                ErrorCode.ROLE_CODE_ALREADY_EXIST,
                () -> roleService.createRole(dto)
        );

        // PostgreSQL 发生唯一约束异常后，
        // 当前事务可能已经进入失败状态，
        // 因此此处不再执行数据库查询。
    }

    // ==================== 修改角色测试 ====================

    /**
     * 测试完整修改角色
     */
    @Test
    void testUpdateRole() {
        RoleVo role = createRole("UPDATE", 10);

        RoleUpdateDto dto = RoleUpdateDto.builder()
                .name("修改后的角色名称")
                .description("修改后的角色描述")
                .sortOrder(20)
                .build();

        RoleVo updated = roleService.updateRole(
                role.getId(),
                dto
        );

        assertEquals(role.getId(), updated.getId());
        assertEquals(role.getCode(), updated.getCode());

        assertEquals(
                "修改后的角色名称",
                updated.getName()
        );

        assertEquals(
                "修改后的角色描述",
                updated.getDescription()
        );

        assertEquals(20, updated.getSortOrder());

        assertEquals(role.getStatus(), updated.getStatus());
        assertEquals(role.getBuiltin(), updated.getBuiltin());
        assertEquals(role.getDeleted(), updated.getDeleted());
    }

    /**
     * 测试部分字段更新
     */
    @Test
    void testUpdatePartialRole() {
        RoleVo role = createRole("PARTIAL", 10);

        RoleUpdateDto dto = RoleUpdateDto.builder()
                .name("部分修改后的角色")
                .build();

        RoleVo updated = roleService.updateRole(
                role.getId(),
                dto
        );

        assertEquals("部分修改后的角色", updated.getName());

        assertEquals(
                role.getDescription(),
                updated.getDescription()
        );

        assertEquals(
                role.getSortOrder(),
                updated.getSortOrder()
        );

        assertEquals(role.getCode(), updated.getCode());
    }

    /**
     * 测试清空角色描述
     */
    @Test
    void testClearRoleDescription() {
        RoleVo role = createRole("CLEAR_DESCRIPTION", 0);

        RoleVo updated = roleService.updateRole(
                role.getId(),
                RoleUpdateDto.builder()
                        .description("")
                        .build()
        );

        assertEquals("", updated.getDescription());
    }

    /**
     * 测试无变化更新
     */
    @Test
    void testUpdateRoleWithoutChanges() {
        RoleVo created = createRole("NO_CHANGES", 10);

        // 重新查询，避免 PostgreSQL 时间精度差异
        RoleVo role = roleService.getRole(created.getId());

        RoleVo updated = roleService.updateRole(
                role.getId(),
                RoleUpdateDto.builder()
                        .name(role.getName())
                        .description(role.getDescription())
                        .sortOrder(role.getSortOrder())
                        .build()
        );

        assertEquals(role, updated);

        assertEquals(
                role.getUpdateTime(),
                updated.getUpdateTime()
        );
    }

    /**
     * 测试修改不存在的角色
     */
    @Test
    void testUpdateNonexistentRole() {
        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> roleService.updateRole(
                        -1L,
                        RoleUpdateDto.builder()
                                .name("不存在的角色")
                                .build()
                )
        );
    }

    // ==================== 查询角色测试 ====================

    /**
     * 测试通过角色Id查询
     */
    @Test
    void testGetRole() {
        RoleVo role = createRole("GET_ID", 0);

        RoleVo result = roleService.getRole(role.getId());

        assertEquals(role.getId(), result.getId());
        assertEquals(role.getCode(), result.getCode());
        assertEquals(role.getName(), result.getName());
    }

    /**
     * 测试通过角色编码查询
     */
    @Test
    void testGetRoleByCode() {
        RoleVo role = createRole("GET_CODE", 0);

        RoleVo result = roleService.getRoleByCode(
                role.getCode()
        );

        assertEquals(role.getId(), result.getId());

        assertEquals(
                role.getId(),
                roleService.requireRoleId(role.getCode())
        );
    }

    /**
     * 测试批量查询角色
     */
    @Test
    void testListRoles() {
        RoleVo first = createRole("LIST_FIRST", 20);
        RoleVo second = createRole("LIST_SECOND", 10);

        List<RoleVo> roles = roleService.listRoles(
                List.of(
                        first.getId(),
                        second.getId(),
                        first.getId(),
                        -1L
                )
        );

        assertEquals(2, roles.size());

        // 默认按照 sortOrder 升序排序
        assertEquals(second.getId(), roles.get(0).getId());
        assertEquals(first.getId(), roles.get(1).getId());

        assertTrue(roleService.listRoles(List.of()).isEmpty());
        assertTrue(roleService.listRoles(null).isEmpty());
    }

    /**
     * 测试角色编码是否存在
     */
    @Test
    void testExistByCode() {
        RoleVo role = createRole("EXISTS", 0);

        assertTrue(
                roleService.existByCode(role.getCode())
        );

        assertFalse(
                roleService.existByCode(testPrefix + "_MISSING")
        );

        assertFalse(roleService.existByCode(""));
        assertFalse(roleService.existByCode(null));
    }

    /**
     * 测试查询不存在的角色
     */
    @Test
    void testGetNonexistentRole() {
        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> roleService.getRole(-1L)
        );
    }

    // ==================== 分页查询测试 ====================

    /**
     * 测试角色分页及条件筛选
     */
    @Test
    void testPageQuery() {
        RoleVo first = createRole("PAGE_FIRST", 10);
        createRole("PAGE_SECOND", 20);

        RolePageQueryDto dto = RolePageQueryDto.builder()
                .name(testPrefix)
                .status(RoleStatus.ACTIVE)
                .builtin(false)
                .pageNumber(1)
                .pageSize(1)
                .sort("sortOrder")
                .order("asc")
                .build();

        PageResult<RoleVo> result =
                roleService.pageQuery(dto);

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
        assertTrue(result.isNext());
        assertFalse(result.isPrevious());
        assertFalse(result.isLast());

        // 查询第二页
        dto.setPageNumber(2);

        PageResult<RoleVo> secondPage =
                roleService.pageQuery(dto);

        assertEquals(1, secondPage.getResults().size());
        assertTrue(secondPage.isLast());
        assertTrue(secondPage.isPrevious());
        assertFalse(secondPage.isNext());
    }

    /**
     * 测试角色分页排序
     */
    @Test
    void testPageQuerySort() {
        RoleVo first = createRole("SORT_FIRST", 10);
        RoleVo second = createRole("SORT_SECOND", 20);
        RoleVo third = createRole("SORT_THIRD", 30);

        RolePageQueryDto dto = RolePageQueryDto.builder()
                .name(testPrefix)
                .sort("sortOrder")
                .order("desc")
                .pageNumber(1)
                .pageSize(10)
                .build();

        PageResult<RoleVo> result =
                roleService.pageQuery(dto);

        assertEquals(3L, result.getTotal());

        assertEquals(
                List.of(
                        third.getId(),
                        second.getId(),
                        first.getId()
                ),
                result.getResults()
                        .stream()
                        .map(RoleVo::getId)
                        .toList()
        );
    }

    /**
     * 测试创建时间范围查询
     */
    @Test
    void testPageQueryTimeRange() {
        RoleVo role = createRole("TIME_RANGE", 0);

        TimeRangeDto timeRange = new TimeRangeDto();

        timeRange.setStartTime(
                role.getCreateTime().minusMinutes(1)
        );

        timeRange.setEndTime(
                role.getCreateTime().plusMinutes(1)
        );

        RolePageQueryDto dto = RolePageQueryDto.builder()
                .name(testPrefix)
                .createTime(timeRange)
                .pageNumber(1)
                .pageSize(10)
                .build();

        PageResult<RoleVo> result =
                roleService.pageQuery(dto);

        assertEquals(1L, result.getTotal());

        assertEquals(
                role.getId(),
                result.getResults().getFirst().getId()
        );

        // 查询不包含该角色创建时间的范围
        timeRange.setStartTime(
                role.getCreateTime().plusDays(1)
        );

        timeRange.setEndTime(
                role.getCreateTime().plusDays(2)
        );

        PageResult<RoleVo> emptyResult =
                roleService.pageQuery(dto);

        assertEquals(0L, emptyResult.getTotal());
        assertTrue(emptyResult.getResults().isEmpty());
    }

    /**
     * 测试查询已启用角色
     */
    @Test
    void testPageQueryEnabled() {
        RoleVo enabled = createRole("ENABLED", 10);
        RoleVo disabled = createRole("DISABLED", 20);

        roleService.disableRole(disabled.getId());

        RoleEnabledPageQueryDto dto =
                RoleEnabledPageQueryDto.builder()
                        .name(testPrefix)
                        .pageNumber(1)
                        .pageSize(10)
                        .build();

        PageResult<RoleVo> result =
                roleService.pageQueryEnabled(dto);

        assertEquals(1L, result.getTotal());

        assertEquals(
                enabled.getId(),
                result.getResults().getFirst().getId()
        );

        assertEquals(
                RoleStatus.ACTIVE,
                result.getResults().getFirst().getStatus()
        );
    }

    // ==================== 角色状态测试 ====================

    /**
     * 测试禁用及启用角色
     */
    @Test
    void testEnableAndDisableRole() {
        RoleVo role = createRole("STATUS", 0);

        assertTrue(roleService.isRoleEnabled(role.getId()));

        roleService.disableRole(role.getId());

        assertFalse(
                roleService.isRoleEnabled(role.getId())
        );

        assertEquals(
                RoleStatus.DISABLED,
                roleService.getRole(role.getId()).getStatus()
        );

        roleService.enableRole(role.getId());

        assertTrue(
                roleService.isRoleEnabled(role.getId())
        );

        assertEquals(
                RoleStatus.ACTIVE,
                roleService.getRole(role.getId()).getStatus()
        );
    }

    /**
     * 测试禁止禁用内置角色
     */
    @Test
    void testDisableBuiltinRole() {
        Long roleId = createBuiltinRole();

        assertBusinessException(
                ErrorCode.ROLE_BUILTIN_CANNOT_DISABLE,
                () -> roleService.disableRole(roleId)
        );
    }

    /**
     * 测试重复启用、禁用角色的幂等性
     */
    @Test
    void testRoleStatusIdempotent() {
        RoleVo role = createRole("IDEMPOTENT", 0);

        Long userId = createUser();

        bindUserRole(userId, role.getId());

        long version = getAuthVersion(userId);

        // 已启用角色再次启用
        roleService.enableRole(role.getId());

        assertEquals(version, getAuthVersion(userId));

        roleService.disableRole(role.getId());

        assertEquals(version + 1, getAuthVersion(userId));

        // 已禁用角色再次禁用
        roleService.disableRole(role.getId());

        assertEquals(version + 1, getAuthVersion(userId));

        roleService.enableRole(role.getId());

        assertEquals(version + 2, getAuthVersion(userId));

        // 已启用角色再次启用
        roleService.enableRole(role.getId());

        assertEquals(version + 2, getAuthVersion(userId));
    }

    // ==================== 角色删除测试 ====================

    /**
     * 测试正常逻辑删除角色
     */
    @Test
    void testDeleteRole() {
        RoleVo role = createRole("DELETE", 0);

        roleService.deleteRole(role.getId());

        assertNull(roleService.getById(role.getId()));

        assertFalse(
                roleService.existByCode(role.getCode())
        );

        assertFalse(
                roleService.isRoleEnabled(role.getId())
        );

        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> roleService.getRole(role.getId())
        );
    }

    /**
     * 测试禁止删除系统内置角色
     */
    @Test
    void testDeleteBuiltinRole() {
        Long roleId = createBuiltinRole();

        assertBusinessException(
                ErrorCode.ROLE_BUILTIN_CANNOT_DELETE,
                () -> roleService.deleteRole(roleId)
        );
    }

    /**
     * 测试删除不存在的角色
     */
    @Test
    void testDeleteNonexistentRole() {
        assertBusinessException(
                ErrorCode.ROLE_NOT_EXIST,
                () -> roleService.deleteRole(-1L)
        );
    }

    // ==================== 安全机制测试 ====================

    /**
     * 测试角色状态变更后更新受影响用户的认证版本
     */
    @Test
    void testUpdateRoleStatusAuthVersion() {
        RoleVo role = createRole("AUTH_STATUS", 0);

        Long firstUserId = createUser();
        Long secondUserId = createUser();
        Long unrelatedUserId = createUser();

        bindUserRole(firstUserId, role.getId());
        bindUserRole(secondUserId, role.getId());

        long firstVersion = getAuthVersion(firstUserId);
        long secondVersion = getAuthVersion(secondUserId);
        long unrelatedVersion = getAuthVersion(unrelatedUserId);

        // 禁用角色
        roleService.disableRole(role.getId());

        assertEquals(
                firstVersion + 1,
                getAuthVersion(firstUserId)
        );

        assertEquals(
                secondVersion + 1,
                getAuthVersion(secondUserId)
        );

        assertEquals(
                unrelatedVersion,
                getAuthVersion(unrelatedUserId)
        );

        // 禁用角色不应该删除用户角色关联
        assertEquals(
                2L,
                userRoleMapper.selectCount(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(
                                        UserRole::getRoleId,
                                        role.getId()
                                )
                )
        );

        // 重新启用角色
        roleService.enableRole(role.getId());

        assertEquals(
                firstVersion + 2,
                getAuthVersion(firstUserId)
        );

        assertEquals(
                secondVersion + 2,
                getAuthVersion(secondUserId)
        );

        assertEquals(
                unrelatedVersion,
                getAuthVersion(unrelatedUserId)
        );
    }

    /**
     * 测试删除角色时清理关联记录，
     * 并更新受影响用户的认证版本
     */
    @Test
    void testDeleteRoleWithRelations() {
        RoleVo role = createRole("DELETE_RELATIONS", 0);

        Long userId = createUser();
        Long permissionId = createPermission();

        bindUserRole(userId, role.getId());

        bindRolePermission(
                role.getId(),
                permissionId
        );

        long version = getAuthVersion(userId);

        roleService.deleteRole(role.getId());

        // 角色已经被逻辑删除
        assertNull(roleService.getById(role.getId()));

        // 用户角色关联已被删除
        assertEquals(
                0L,
                userRoleMapper.selectCount(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(
                                        UserRole::getRoleId,
                                        role.getId()
                                )
                )
        );

        // 角色权限关联已被删除
        assertEquals(
                0L,
                rolePermissionMapper.selectCount(
                        new LambdaQueryWrapper<RolePermission>()
                                .eq(
                                        RolePermission::getRoleId,
                                        role.getId()
                                )
                )
        );

        // 用户本身没有被删除
        assertNotNull(userService.getById(userId));

        // 权限本身没有被删除
        assertNotNull(
                permissionMapper.selectById(permissionId)
        );

        // 用户认证版本增加1
        assertEquals(
                version + 1,
                getAuthVersion(userId)
        );
    }
}