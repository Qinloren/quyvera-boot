package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.LikeConvert;
import com.zeeyeh.quyvera.mapper.LikeMapper;
import com.zeeyeh.quyvera.model.domain.Comment;
import com.zeeyeh.quyvera.model.domain.Like;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.dto.like.LikePageQueryDto;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.enums.*;
import com.zeeyeh.quyvera.model.vo.LikeVo;
import com.zeeyeh.quyvera.service.CommentService;
import com.zeeyeh.quyvera.service.LikeService;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.PostService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 点赞表 Service服务接口实现
 * @author Administrator
 * @date  2026-12-26 21:39:45
 */
@Service
public class LikeServiceImpl extends ServiceImpl<LikeMapper, Like> implements LikeService {

    private final Snowflake snowflake;
    private final LikeConvert likeConvert;
    private final PostService postService;
    private final CommentService commentService;
    private final Map<String, SFunction<Like, ?>> sortFields = Map.of(
            "createTime", Like::getCreateTime
    );
    private final NotificationService notificationService;

    public LikeServiceImpl(Snowflake snowflake, LikeConvert likeConvert, PostService postService, CommentService commentService, NotificationService notificationService) {
        this.snowflake = snowflake;
        this.likeConvert = likeConvert;
        this.postService = postService;
        this.commentService = commentService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long userId, LikeTargetType type, Long targetId) {
        Like like = new Like();
        like.setId(snowflake.nextId());
        like.setUserId(userId);
        like.setTargetType(type);
        like.setTargetId(targetId);
        like.setCreateTime(OffsetDateTime.now());
        if (this.getBaseMapper().saveLike(like) == 0) {
            return;
        }
        switch (type) {
            case POST -> postService.incrementStatCount(targetId, PostStatType.LIKE);
            case COMMENT -> commentService.incrementStatCount(targetId, CommentStatType.LIKE);
        }
        createLikeNotification(userId, type, targetId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Long userId, LikeTargetType type, Long targetId) {
        if (!this.lambdaUpdate()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, type)
                .eq(Like::getTargetId, targetId)
                .remove()) {
            return;
        }
        switch (type) {
            case POST -> postService.decrementStatCount(targetId, PostStatType.LIKE);
            case COMMENT -> commentService.decrementStatCount(targetId, CommentStatType.LIKE);
        }
    }

    @Override
    public boolean isLike(Long userId, LikeTargetType type, Long targetId) {
        return this.lambdaQuery()
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, type)
                .eq(Like::getTargetId, targetId)
                .count() > 0;
    }

    @Override
    public List<LikeVo> batchIsLiked(Long userId, LikeTargetType type, Collection<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return List.of();
        }
        List<Like> likes = this.lambdaQuery()
                .select(Like::getId, Like::getUserId, Like::getTargetType, Like::getTargetId, Like::getCreateTime)
                .eq(Like::getUserId, userId)
                .eq(Like::getTargetType, type)
                .in(Like::getTargetId, targetIds)
                .list();
        return likeConvert.toVoList(likes);
    }

    @Override
    public long countLikes(LikeTargetType type, Long targetId) {
        return this.lambdaQuery()
                .eq(Like::getTargetType, type)
                .eq(Like::getTargetId, targetId)
                .count();
    }

    @Override
    public PageResult<LikeVo> listUserLikes(LikePageQueryDto dto) {
        Page<Like> likePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Like> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Like::getUserId, dto.getUserId())
                .eq(Like::getTargetType, dto.getTargetType());
        Page<Like> page = this.page(likePage, queryWrapper);
        List<LikeVo> list = likeConvert.toVoList(page.getRecords());
        return new PageResult<>(
                list,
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

    /**
     * 创建点赞通知
     * @param userId 触发者Id
     * @param type 点赞类型
     * @param targetId 目标Id
     */
    private void createLikeNotification(Long userId, LikeTargetType type, Long targetId) {
        NotificationCreateDto notificationCreateDto = new NotificationCreateDto();
        notificationCreateDto.setSenderId(userId);
        notificationCreateDto.setTargetId(targetId);
        switch (type) {
            case POST -> {
                Post post = postService.getById(targetId);
                if (post == null || userId.equals(post.getUserId())) {
                    return;
                }
                notificationCreateDto.setReceiverId(post.getUserId());
                notificationCreateDto.setType(NotificationType.LIKE_POST);
                notificationCreateDto.setTargetType(NotificationTargetType.POST);
                notificationCreateDto.setPostId(post.getId());
                notificationCreateDto.setTitle("收到新的点赞");
                notificationCreateDto.setContent("有人点赞了你的帖子。");
            }
            case COMMENT -> {
                Comment comment = commentService.getById(targetId);
                if (comment == null || userId.equals(comment.getUserId())) {
                    return;
                }
                notificationCreateDto.setReceiverId(comment.getUserId());
                notificationCreateDto.setType(NotificationType.LIKE_COMMENT);
                notificationCreateDto.setTargetType(NotificationTargetType.COMMENT);
                notificationCreateDto.setPostId(comment.getPostId());
                notificationCreateDto.setTitle("收到新的点赞");
                notificationCreateDto.setContent("有人点赞了你的评论。");
            }
        }
        notificationService.createNotification(notificationCreateDto);
    }
}




