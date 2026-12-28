package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.zeeyeh.quyvera.convert.PostConvert;
import com.zeeyeh.quyvera.mapper.PostMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.dto.post.*;
import com.zeeyeh.quyvera.model.enums.*;
import com.zeeyeh.quyvera.model.vo.PostVo;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.PostService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 帖子表 Service服务接口实现
 * @author Qinloren
 * @date 2026-12-24 15:02:22
 */
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final PostConvert postConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Post, ?>> sortFields = Map.of(
            "viewCount", Post::getViewCount,
            "likeCount", Post::getLikeCount,
            "commentCount", Post::getCommentCount,
            "favoriteCount", Post::getFavoriteCount,
            "createTime", Post::getCreateTime,
            "updateTime", Post::getUpdateTime
    );
    private final NotificationService notificationService;

    public PostServiceImpl(PostConvert postConvert, Snowflake snowflake, NotificationService notificationService) {
        this.postConvert = postConvert;
        this.snowflake = snowflake;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo createPost(PostCreateDto dto) {
        Post post = postConvert.toEntity(dto);
        post.setId(snowflake.nextId());
        post.setCreateTime(OffsetDateTime.now());
        post.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(post), ErrorCode.POST_CREATE_FAILED);
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo publishPost(PostPublishDto dto) {
        Post post = postConvert.toEntity(dto);
        post.setId(snowflake.nextId());
        post.setStatus(PostStatus.PENDING);
        post.setIsTop(false);
        post.setIsEssence(false);
        post.setIsLocked(false);
        post.setCreateTime(OffsetDateTime.now());
        post.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(post), ErrorCode.POST_PUBLISH_FAILED);
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo updatePost(Long postId, PostUpdateDto dto) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        PostStatus oldStatus = post.getStatus();
        boolean isUpdateUserId = dto.getUserId() != null && !Objects.equals(post.getUserId(), dto.getUserId());
        boolean isUpdatePlateId = dto.getPlateId() != null && !Objects.equals(post.getPlateId(), dto.getPlateId());
        boolean isUpdateTitle = StrUtil.isNotBlank(dto.getTitle()) && !Objects.equals(post.getTitle(), dto.getTitle());
        boolean isUpdateSummary = StrUtil.isNotBlank(dto.getSummary()) && !Objects.equals(post.getSummary(), dto.getSummary());
        boolean isUpdateContent = StrUtil.isNotBlank(dto.getContent()) && !Objects.equals(post.getContent(), dto.getContent());
        boolean isUpdatePostTypeId = dto.getPostTypeId() != null && !Objects.equals(post.getPostTypeId(), dto.getPostTypeId());
        boolean isUpdateStatus = dto.getStatus() != null && !Objects.equals(post.getStatus(), dto.getStatus());
        boolean isUpdateIsTop = dto.getIsTop() != null && !Objects.equals(post.getIsTop(), dto.getIsTop());
        boolean isUpdateIsEssence = dto.getIsEssence() != null && !Objects.equals(post.getIsEssence(), dto.getIsEssence());
        boolean isUpdateIsLocked = dto.getIsLocked() != null && !Objects.equals(post.getIsLocked(), dto.getIsLocked());
        boolean isUpdateViewCount = dto.getViewCount() != null && !Objects.equals(post.getViewCount(), dto.getViewCount());
        boolean isUpdateLikeCount = dto.getLikeCount() != null && !Objects.equals(post.getLikeCount(), dto.getLikeCount());
        boolean isUpdateCommentCount = dto.getCommentCount() != null && !Objects.equals(post.getCommentCount(), dto.getCommentCount());
        boolean isUpdateFavoriteCount = dto.getFavoriteCount() != null && !Objects.equals(post.getFavoriteCount(), dto.getFavoriteCount());
        if (!isUpdateUserId && !isUpdatePlateId && !isUpdateTitle && !isUpdateSummary && !isUpdateContent && !isUpdatePostTypeId && !isUpdateStatus && !isUpdateIsTop && !isUpdateIsEssence && !isUpdateIsLocked && !isUpdateViewCount && !isUpdateLikeCount && !isUpdateCommentCount && !isUpdateFavoriteCount) {
            return postConvert.toVo(post);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdateUserId, Post::getUserId, dto.getUserId())
                .set(isUpdatePlateId, Post::getPlateId, dto.getPlateId())
                .set(isUpdateTitle, Post::getTitle, dto.getTitle())
                .set(isUpdateSummary, Post::getSummary, dto.getSummary())
                .set(isUpdateContent, Post::getContent, dto.getContent())
                .set(isUpdatePostTypeId, Post::getPostTypeId, dto.getPostTypeId())
                .set(isUpdateStatus, Post::getStatus, dto.getStatus())
                .set(isUpdateIsTop, Post::getIsTop, dto.getIsTop())
                .set(isUpdateIsEssence, Post::getIsEssence, dto.getIsEssence())
                .set(isUpdateIsLocked, Post::getIsLocked, dto.getIsLocked())
                .set(isUpdateViewCount, Post::getViewCount, dto.getViewCount())
                .set(isUpdateLikeCount, Post::getLikeCount, dto.getLikeCount())
                .set(isUpdateCommentCount, Post::getCommentCount, dto.getCommentCount())
                .set(isUpdateFavoriteCount, Post::getFavoriteCount, dto.getFavoriteCount())
                .eq(Post::getId, postId)
                .update(), ErrorCode.POST_UPDATE_FAILED);
        post = this.getById(postId);
        if (isUpdateStatus && oldStatus == PostStatus.PENDING
                && (dto.getStatus() == PostStatus.PUBLISHED || dto.getStatus() == PostStatus.REJECTED)) {
            createPostAuditNotification(post, dto.getStatus());
        }
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo updateStatus(Long postId, PostStatus status) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        boolean shouldNotify = post.getStatus() == PostStatus.PENDING
                && (status == PostStatus.PUBLISHED || status == PostStatus.REJECTED);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Post::getStatus, status)
                .eq(Post::getId, postId)
                .update(), ErrorCode.POST_STATUS_UPDATE_FAILED);
        post.setStatus(status);
        if (shouldNotify) {
            createPostAuditNotification(post, status);
        }
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        BusinessAsserts.check(!this.removeById(postId), ErrorCode.POST_DELETE_FAILED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo getPost(Long postId) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        this.incrementStatCount(post.getId(), PostStatType.VIEW);
        return postConvert.toVo(post);
    }

    @Override
    public PageResult<PostVo> pageQuery(PostPageQueryDto dto) {
        Page<Post> postPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Post> queryChainWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryChainWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryChainWrapper.eq(dto.getUserId() != null, Post::getUserId, dto.getUserId())
                .eq(dto.getPlateId() != null, Post::getPlateId, dto.getPlateId())
                .like(StrUtil.isNotBlank(dto.getTitle()), Post::getTitle, dto.getTitle())
                .like(StrUtil.isNotBlank(dto.getSummary()), Post::getSummary, dto.getSummary())
                .like(StrUtil.isNotBlank(dto.getContent()), Post::getContent, dto.getContent())
                .eq(dto.getPostTypeId() != null, Post::getPostTypeId, dto.getPostTypeId())
                .eq(dto.getStatus() != null, Post::getStatus, dto.getStatus())
                .eq(dto.getIsTop() != null, Post::getIsTop, dto.getIsTop())
                .eq(dto.getIsEssence() != null, Post::getIsEssence, dto.getIsEssence())
                .eq(dto.getIsLocked() != null, Post::getIsLocked, dto.getIsLocked());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, Post::getCreateTime, dto.getCreateTimeRange());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, Post::getUpdateTime, dto.getUpdateTimeRange());
        return buildPageResult(postPage, queryChainWrapper);
    }

    @Override
    public PageResult<PostVo> search(PostSearchPageQueryDto dto) {
        Page<Post> postPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.eq(Post::getStatus, PostStatus.PUBLISHED)
                .eq(dto.getPostTypeId() != null, Post::getPostTypeId, dto.getPostTypeId())
                .like(Post::getTitle, dto.getKey()).or()
                .like(Post::getSummary, dto.getKey()).or()
                .like(Post::getContent, dto.getKey());
        return buildPageResult(postPage, queryWrapper);
    }

    @NonNull
    private PageResult<PostVo> buildPageResult(Page<Post> postPage, LambdaQueryWrapper<Post> queryWrapper) {
        Page<Post> page = this.page(postPage, queryWrapper);
        List<PostVo> list = postConvert.toVoList(page.getRecords());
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementStatCount(Long postId, PostStatType type) {
        Preconditions.checkNotNull(postId, "帖子Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        BusinessAsserts.check(
                this.getBaseMapper().incrementStatCount(postId, type) == 0,
                ErrorCode.POST_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decrementStatCount(Long postId, PostStatType type) {
        Preconditions.checkNotNull(postId, "帖子Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        Preconditions.checkArgument(type != PostStatType.VIEW, "不支持的类型");
        BusinessAsserts.check(
                this.getBaseMapper().decrementStatCount(postId, type) == 0,
                ErrorCode.POST_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMetaFlag(Long postId, PostMetaFlagType type, Boolean enabled) {
        Preconditions.checkNotNull(postId, "帖子Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        Preconditions.checkNotNull(enabled, "状态不能为空");
        BusinessAsserts.check(
                this.getBaseMapper().updateMetaFlag(postId, type, enabled) == 0,
                ErrorCode.POST_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPost(PostAuditDto dto) {
        // 校验审核状态
        BusinessAsserts.check(
                dto == null
                        || dto.getPostId() == null
                        || (dto.getStatus() != PostStatus.PUBLISHED
                        && dto.getStatus() != PostStatus.REJECTED),
                ErrorCode.POST_INVALID_AUDIT_STATUS
        );
        // 查询帖子
        Post post = this.getById(dto.getPostId());
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);

        // 仅允许审核待审核帖子
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Post::getStatus, dto.getStatus())
                .eq(Post::getId, dto.getPostId())
                .eq(Post::getStatus, PostStatus.PENDING)
                .update(), ErrorCode.POST_STATUS_UPDATE_FAILED);

        // 创建审核结果通知
        createPostAuditNotification(post, dto.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAuditPost(Collection<PostAuditDto> dto) {
        BusinessAsserts.check(dto == null || dto.isEmpty(), ErrorCode.POST_AUDIT_COLLECTION_EMPTY);
        // 使用 LinkedHashMap 去重，同时保留审核顺序
        Map<Long, PostAuditDto> auditMap = new LinkedHashMap<>();
        for (PostAuditDto auditDto : dto) {
            BusinessAsserts.check(
                    auditDto == null || auditDto.getPostId() == null || (auditDto.getStatus() != PostStatus.PUBLISHED && auditDto.getStatus() != PostStatus.REJECTED),
                    ErrorCode.POST_INVALID_AUDIT_STATUS);
            PostAuditDto previous = auditMap.putIfAbsent(auditDto.getPostId(), auditDto);
            // 同一批次不能对同一帖子提交不同审核结果
            BusinessAsserts.check(previous != null && previous.getStatus() != auditDto.getStatus(), ErrorCode.POST_INVALID_AUDIT_STATUS);
        }
        // 批量查询帖子
        List<Long> postIds = new ArrayList<>(auditMap.keySet());
        List<Post> posts = this.listByIds(postIds);
        // 转换为 Map
        Map<Long, Post> postMap = posts.stream().collect(Collectors.toMap(Post::getId, Function.identity()));
        // 检查帖子是否全部存在
        BusinessAsserts.check(postMap.size() != postIds.size(), ErrorCode.POST_NOT_EXIST);
        // 执行批量审核
        for (PostAuditDto auditDto : auditMap.values()) {
            Post post = postMap.get(auditDto.getPostId());
            // 仅允许审核待审核帖子
            BusinessAsserts.check(!this.lambdaUpdate()
                    .set(Post::getStatus, auditDto.getStatus())
                    .eq(Post::getId, auditDto.getPostId())
                    .eq(Post::getStatus, PostStatus.PENDING)
                    .update(), ErrorCode.POST_STATUS_UPDATE_FAILED);
            // 创建审核结果通知
            createPostAuditNotification(post, auditDto.getStatus());
        }
    }

    /**
     * 创建帖子审核结果通知
     * @param post 帖子
     * @param status 帖子状态
     */
    private void createPostAuditNotification(Post post, PostStatus status) {
        if (post == null || post.getUserId() == null) {
            return;
        }
        boolean approved = status == PostStatus.PUBLISHED;
        notificationService.createNotification(NotificationCreateDto.builder()
                        .receiverId(post.getUserId())
                        .type(NotificationType.SYSTEM)
                        .targetType(NotificationTargetType.POST)
                        .targetId(post.getId())
                        .postId(post.getId())
                        .title(approved ? "帖子审核通过" : "帖子审核未通过")
                        .content(approved ? "你的帖子已通过审核" : "你的帖子未通过审核")
                .build());
    }
}




