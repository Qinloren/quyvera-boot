package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.UserConvert;
import com.zeeyeh.quyvera.event.UserSecurityChangedEvent;
import com.zeeyeh.quyvera.mapper.RoleMapper;
import com.zeeyeh.quyvera.mapper.UserMapper;
import com.zeeyeh.quyvera.mapper.UserRoleMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Role;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.domain.UserRole;
import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import com.zeeyeh.quyvera.model.dto.user.UserCreateDto;
import com.zeeyeh.quyvera.model.dto.user.UserPageQueryDto;
import com.zeeyeh.quyvera.model.dto.user.UserRegisterDto;
import com.zeeyeh.quyvera.model.dto.user.UserUpdateDto;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.UserVo;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import com.zeeyeh.quyvera.util.query.UserRefQuery;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 用户表 Service 服务接口实现
 * @author Qinloren
 * @date 2026-12-21 13:11:43
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserConvert userConvert;
    private final Snowflake snowflake;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    /**
     * 用户分页排序字段映射
     */
    private final Map<String, SFunction<User, ?>> sortFields = Map.of(
            "createTime", User::getCreateTime,
            "updateTime", User::getUpdateTime,
            "lastLoginTime", User::getLastLoginTime
    );

    public UserServiceImpl(UserConvert userConvert, Snowflake snowflake, PasswordEncoder passwordEncoder, ApplicationEventPublisher applicationEventPublisher, RoleMapper roleMapper, UserRoleMapper userRoleMapper) {
        this.userConvert = userConvert;
        this.snowflake = snowflake;
        this.passwordEncoder = passwordEncoder;
        this.applicationEventPublisher = applicationEventPublisher;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVo createUser(UserCreateDto dto) {
        BusinessAsserts.check(this.existsByUsername(dto.getUsername()), ErrorCode.USERNAME_ALREADY_EXIST);
        BusinessAsserts.check(this.existsByEmail(dto.getEmail()), ErrorCode.EMAIL_ALREADY_EXIST);
        BusinessAsserts.check(this.existsByPhone(dto.getPhone()), ErrorCode.PHONE_ALREADY_EXIST);
        User user = userConvert.toEntity(dto);
        user.setId(snowflake.nextId());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setCreateTime(OffsetDateTime.now());
        user.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(user), ErrorCode.USER_CREATE_FAILED);
        assignDefaultUserRole(user.getId());
        return userConvert.toVo(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVo registerUser(UserRegisterDto dto, String registerIp) {
        String email = dto.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        BusinessAsserts.check(this.existsByUsername(dto.getUsername()), ErrorCode.USERNAME_ALREADY_EXIST);
        BusinessAsserts.check(this.lambdaQuery().apply("LOWER(email) = {0}", email).exists(), ErrorCode.EMAIL_ALREADY_EXIST);
        BusinessAsserts.check(this.existsByPhone(dto.getPhone()), ErrorCode.PHONE_ALREADY_EXIST);

        User user = new User();
        user.setId(snowflake.nextId());
        user.setUsername(dto.getUsername().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(email);
        user.setPhone(StrUtil.isBlank(dto.getPhone()) ? null : dto.getPhone().trim());
        user.setEmailVerified(true);
        user.setStatus(UserStatus.NORMAL);
        user.setRegisterIp(registerIp);
        user.setAuthVersion(0L);
        user.setDeleted(false);
        user.setCreateTime(OffsetDateTime.now());
        user.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(user), ErrorCode.USER_CREATE_FAILED);
        assignDefaultUserRole(user.getId());
        return userConvert.toVo(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVo updateUser(Long userId, UserUpdateDto dto) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        boolean isUpdateUsername = StrUtil.isNotBlank(dto.getUsername()) && !Objects.equals(dto.getUsername(), user.getUsername());
        boolean isUpdateEmail = StrUtil.isNotBlank(dto.getEmail()) && !Objects.equals(dto.getEmail(), user.getEmail());
        boolean isUpdatePhone = StrUtil.isNotBlank(dto.getPhone()) && !Objects.equals(dto.getPhone(), user.getPhone());
        boolean isUpdateStatus = dto.getStatus() != null && dto.getStatus() != user.getStatus();
        if (isUpdateUsername) {
            BusinessAsserts.check(this.lambdaQuery()
                    .eq(User::getUsername, dto.getUsername())
                    .ne(User::getId, userId)
                    .exists(), ErrorCode.USERNAME_ALREADY_EXIST);
        }
        if (isUpdateEmail) {
            BusinessAsserts.check(this.lambdaQuery()
                    .apply("LOWER(email) = {0}", dto.getEmail().trim().toLowerCase(java.util.Locale.ROOT))
                    .ne(User::getId, userId)
                    .exists(), ErrorCode.EMAIL_ALREADY_EXIST);
        }
        if (isUpdatePhone) {
            BusinessAsserts.check(this.lambdaQuery()
                    .eq(User::getPhone, dto.getPhone())
                    .ne(User::getId, userId)
                    .exists(), ErrorCode.PHONE_ALREADY_EXIST);
        }
        if (!isUpdateUsername && !isUpdateEmail && !isUpdatePhone && !isUpdateStatus) {
            return userConvert.toVo(user);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdateUsername, User::getUsername, dto.getUsername())
                .set(isUpdateEmail, User::getEmail, dto.getEmail() == null ? null : dto.getEmail().trim().toLowerCase(java.util.Locale.ROOT))
                .set(isUpdateEmail, User::getEmailVerified, false)
                .set(isUpdatePhone, User::getPhone, dto.getPhone())
                .set(isUpdateStatus, User::getStatus, dto.getStatus())
                .eq(User::getId, userId)
                .setSql(isUpdateStatus || isUpdateUsername || isUpdateEmail, "auth_version = auth_version + 1")
                .update(), ErrorCode.USER_UPDATE_FAILED);
        if (isUpdateStatus || isUpdateUsername || isUpdateEmail) {
            applicationEventPublisher.publishEvent(new UserSecurityChangedEvent(userId));
        }
        user = this.getById(userId);
        return userConvert.toVo(user);
    }

    @Override
    public UserVo getUser(UserRef ref) {
        Long userId = this.requireUserId(ref);
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        return userConvert.toVo(user);
    }

    /**
     * 获取用户Id
     * @param ref 用户标识
     * @return 用户Id
     */
    @Override
    public Long requireUserId(UserRef ref) {
        if (ref instanceof UserRef.ByUserId(Long userId)) {
            return userId;
        }
        User user = this.getBaseMapper().selectOne(UserRefQuery.build(ref).select(User::getId));
        return user == null ? null : user.getId();
    }

    @Override
    public List<UserVo> listUserByIds(Collection<Long> userIds) {
        return userConvert.toVoList(this.listByIds(userIds));
    }

    @Override
    public boolean verifyPassword(Long userId, String password) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        return passwordEncoder.matches(password, user.getPassword());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        BusinessAsserts.check(
                !passwordEncoder.matches(oldPassword, user.getPassword()),
                ErrorCode.USER_PASSWORD_ERROR
        );
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(User::getPassword, passwordEncoder.encode(newPassword))
                .eq(User::getId, user.getId())
                .eq(User::getPassword, user.getPassword())
                .setSql("auth_version = auth_version + 1")
                .update(), ErrorCode.USER_UPDATE_FAILED);
        applicationEventPublisher.publishEvent(new UserSecurityChangedEvent(userId));
    }

    @Override
    public void updateLastLogin(Long userId, String loginIp) {
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(User::getLastLoginTime, DateUtil.date())
                .set(User::getLastLoginIp, loginIp)
                .eq(User::getId, userId)
                .update(), ErrorCode.USER_UPDATE_FAILED);
    }

    @Override
    public boolean existsByUsername(String username) {
        return StrUtil.isNotBlank(username) && this.lambdaQuery()
                .eq(User::getUsername, username)
                .exists();
    }

    @Override
    public boolean existsByPhone(String phone) {
        return StrUtil.isNotBlank(phone) && this.lambdaQuery()
                .eq(User::getPhone, phone)
                .exists();
    }

    @Override
    public boolean existsByEmail(String email) {
        return StrUtil.isNotBlank(email) && this.lambdaQuery()
                .eq(User::getEmail, email)
                .exists();
    }


    /**
     * 为新用户分配默认普通用户角色
     * @param userId 用户Id
     */
    private void assignDefaultUserRole(Long userId) {
        Role userRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, "USER").eq(Role::getStatus, RoleStatus.ACTIVE));
        if (userRole == null) {
            throw new IllegalStateException("默认普通用户角色不存在或未启用");
        }
        UserRole userRoleRelation = new UserRole();
        userRoleRelation.setId(snowflake.nextId());
        userRoleRelation.setUserId(userId);
        userRoleRelation.setRoleId(userRole.getId());
        userRoleRelation.setCreateBy(null);
        userRoleRelation.setCreateTime(OffsetDateTime.now());
        if (userRoleMapper.insert(userRoleRelation) != 1) {
            throw new IllegalStateException("默认普通用户角色分配失败");
        }
    }


    @Override
    public PageResult<UserVo> pageQuery(UserPageQueryDto dto) {
        Page<User> userPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        String keyword = StrUtil.trim(dto.getKeyword());
        queryWrapper.and(StrUtil.isNotBlank(keyword), wrapper ->
                wrapper.like(User::getUsername, keyword).or()
                        .like(User::getEmail, keyword).or()
                        .like(User::getPhone, keyword)
        );
        queryWrapper.eq(dto.getStatus() != null, User::getStatus, dto.getStatus());
        queryWrapper.eq(dto.getEmailVerified() != null, User::getEmailVerified, dto.getEmailVerified());
        TimeRangeQuery.applyTimeRange(queryWrapper, User::getCreateTime, dto.getCreateTimeRange());
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.orderByAsc(User::getId);
        Page<User> page = this.page(userPage, queryWrapper);
        List<UserVo> records = userConvert.toVoList(page.getRecords());
        return new PageResult<>(
                records,
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getCurrent() == 1,
                page.getCurrent() >= page.getPages(),
                page.hasPrevious(),
                page.hasNext()
        );
    }
}
