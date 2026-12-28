package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.github.yulichang.toolkit.JoinWrappers;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.google.common.base.Preconditions;
import com.zeeyeh.quyvera.mapper.FollowMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Follow;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.dto.follow.FollowPageQueryDto;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import com.zeeyeh.quyvera.model.vo.FollowUserVo;
import com.zeeyeh.quyvera.service.FollowService;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.SecurityUtil;
import com.zeeyeh.quyvera.util.query.SortQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * 关注表 Service服务接口实现
* @author Qinloren
* @date 2026-12-27 14:30:40
*/
@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {

    private final UserService userService;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Follow, ?>> sortFields = Map.of(
            "createTime", Follow::getCreateTime
    );
    private final NotificationService notificationService;

    public FollowServiceImpl(UserService userService, Snowflake snowflake, NotificationService notificationService) {
        this.userService = userService;
        this.snowflake = snowflake;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long followUserId) {
        Long userId = SecurityUtil.getCurrentUserId();
        Preconditions.checkNotNull(userId, "无法获取到当前用户信息");
        Preconditions.checkArgument(followUserId != null && followUserId > 0, "目标用户Id不合法");
        Preconditions.checkArgument(!userId.equals(followUserId), "不能关注自己");
        User user = userService.getById(followUserId);
        BusinessAsserts.check(user == null, ErrorCode.USER_NOT_EXIST);
        Follow follow = new Follow();
        follow.setId(snowflake.nextId());
        follow.setUserId(userId);
        follow.setFollowUserId(followUserId);
        follow.setCreateTime(OffsetDateTime.now());
        if (this.getBaseMapper().saveFollow(follow) == 0) {
            return;
        }
        notificationService.createNotification(NotificationCreateDto.builder()
                        .receiverId(followUserId)
                        .senderId(userId)
                        .type(NotificationType.FOLLOW)
                        .targetType(NotificationTargetType.USER)
                        .targetId(userId)
                        .title("收到新的关注")
                        .content("有人关注了你。")
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long followUserId) {
        Long userId = SecurityUtil.getCurrentUserId();
        Preconditions.checkNotNull(userId, "无法获取到当前用户信息");
        Preconditions.checkArgument(followUserId != null && followUserId > 0, "目标用户Id不合法");
        this.lambdaUpdate()
                .eq(Follow::getUserId, userId)
                .eq(Follow::getFollowUserId, followUserId)
                .remove();
    }

    @Override
    public boolean isFollowing(Long followUserId) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null || followUserId == null) {
            return false;
        }
        return this.lambdaQuery()
                .eq(Follow::getUserId, userId)
                .eq(Follow::getFollowUserId, followUserId)
                .exists();
    }

    @Override
    public long getFollowCount(Long userId) {
        return this.lambdaQuery()
                .eq(Follow::getUserId, userId)
                .count();
    }

    @Override
    public long getFollowerCount(Long userId) {
        return this.lambdaQuery()
                .eq(Follow::getFollowUserId, userId)
                .count();
    }

    @Override
    public PageResult<FollowUserVo> pageFollowing(FollowPageQueryDto dto) {
        return queryFollowPage(dto, true);
    }

    @Override
    public PageResult<FollowUserVo> pageFollowers(FollowPageQueryDto dto) {
        return queryFollowPage(dto, false);
    }

    /**
     * 关注关系分页查询
     * @param dto 分页查询参数
     * @param following 是否查询关注列表
     * @return 关注用户分页结果
     */
    private PageResult<FollowUserVo> queryFollowPage(FollowPageQueryDto dto, boolean following) {
        Page<FollowUserVo> userPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        MPJLambdaWrapper<Follow> wrapper = JoinWrappers.lambda(Follow.class)
                .selectAssociation(User.class, FollowUserVo::getUser)
                .selectAs(Follow::getCreateTime, FollowUserVo::getFollowTime)
                .innerJoin(User.class, User::getId, following ? Follow::getFollowUserId : Follow::getUserId)
                .eq(following ? Follow::getUserId : Follow::getFollowUserId, dto.getUserId());
        SortQuery.applySort(wrapper, dto.getSort(), dto.getOrder(), sortFields);
        wrapper.orderByDesc(Follow::getId);
        Page<FollowUserVo> page = this.getBaseMapper().selectJoinPage(userPage, FollowUserVo.class, wrapper);
        return new PageResult<>(
                page.getRecords(),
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

    @Override
    public boolean isMutualFollowing(Long userId, Long targetUserId) {
        if (userId == null || targetUserId == null || userId.equals(targetUserId)) {
            return false;
        }
        if (!this.lambdaQuery()
                .eq(Follow::getUserId, userId)
                .eq(Follow::getFollowUserId, targetUserId)
                .exists()) {
            return false;
        }
        return this.lambdaQuery()
                .eq(Follow::getUserId, targetUserId)
                .eq(Follow::getFollowUserId, userId)
                .exists();
    }
}




