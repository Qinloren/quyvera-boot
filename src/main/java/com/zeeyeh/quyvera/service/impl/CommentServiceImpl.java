package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.zeeyeh.quyvera.convert.CommentConvert;
import com.zeeyeh.quyvera.mapper.CommentMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Comment;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.dto.comment.*;
import com.zeeyeh.quyvera.model.dto.notification.NotificationCreateDto;
import com.zeeyeh.quyvera.model.enums.CommentStatType;
import com.zeeyeh.quyvera.model.enums.CommentStatus;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import com.zeeyeh.quyvera.model.vo.CommentVo;
import com.zeeyeh.quyvera.service.CommentService;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.PostService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 评论表 Service服务接口实现
* @author Qinloren
* @date  2026-12-26 17:19:19
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final CommentConvert commentConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Comment, ?>> sortFields = Map.of(
            "createTime", Comment::getCreateTime
    );
    private final PostService postService;
    private final NotificationService notificationService;

    public CommentServiceImpl(CommentConvert commentConvert, Snowflake snowflake, PostService postService, NotificationService notificationService) {
        this.commentConvert = commentConvert;
        this.snowflake = snowflake;
        this.postService = postService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVo createComment(CommentCreateDto dto) {
        Comment comment = commentConvert.toEntity(dto);
        comment.setId(snowflake.nextId());
        comment.setCreateTime(OffsetDateTime.now());
        comment.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(comment), ErrorCode.COMMENT_CREATE_FAILED);
        if (comment.getStatus() == CommentStatus.PUBLISHED) {
            createInteractionNotification(comment);
        }
        return commentConvert.toVo(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVo publishComment(CommentPublishDto dto) {
        Comment comment = commentConvert.toEntity(dto);
        comment.setId(snowflake.nextId());
        comment.setStatus(CommentStatus.PENDING);
        comment.setCreateTime(OffsetDateTime.now());
        comment.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(comment), ErrorCode.COMMENT_CREATE_FAILED);
        return commentConvert.toVo(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVo updateComment(Long commentId, CommentUpdateDto dto) {
        Comment comment = this.getById(commentId);
        BusinessAsserts.check(comment == null, ErrorCode.COMMENT_NOT_EXIST);
        CommentStatus oldStatus = comment.getStatus();
        boolean isUpdatePostId = dto.getPostId() != null && !Objects.equals(comment.getPostId(), dto.getPostId());
        boolean isUpdateUserId = dto.getUserId() != null && !Objects.equals(comment.getUserId(), dto.getUserId());
        boolean isUpdateParentId = dto.getParentId() != null && !Objects.equals(comment.getParentId(), dto.getParentId());
        boolean isUpdateReplyUserId = dto.getReplyUserId() != null && !Objects.equals(comment.getReplyUserId(), dto.getReplyUserId());
        boolean isUpdateContent = StrUtil.isNotBlank(dto.getContent()) && !Objects.equals(comment.getContent(), dto.getContent());
        boolean isUpdateStatus = dto.getStatus() != null && !Objects.equals(comment.getStatus(), dto.getStatus());
        boolean isUpdateLikeCount = dto.getLikeCount() != null && !Objects.equals(comment.getLikeCount(), dto.getLikeCount());
        boolean isUpdateFavoriteCount = dto.getFavoriteCount() != null && !Objects.equals(comment.getFavoriteCount(), dto.getFavoriteCount());
        if (!isUpdatePostId && !isUpdateUserId && !isUpdateParentId && !isUpdateReplyUserId && !isUpdateContent && !isUpdateStatus && !isUpdateLikeCount && !isUpdateFavoriteCount) {
            return commentConvert.toVo(comment);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdatePostId, Comment::getPostId, dto.getPostId())
                .set(isUpdateUserId, Comment::getUserId, dto.getUserId())
                .set(isUpdateParentId, Comment::getParentId, dto.getParentId())
                .set(isUpdateReplyUserId, Comment::getReplyUserId, dto.getReplyUserId())
                .set(isUpdateContent, Comment::getContent, dto.getContent())
                .set(isUpdateStatus, Comment::getStatus, dto.getStatus())
                .set(isUpdateLikeCount, Comment::getLikeCount, dto.getLikeCount())
                .set(isUpdateFavoriteCount, Comment::getFavoriteCount, dto.getFavoriteCount())
                .eq(Comment::getId, commentId)
                .update(), ErrorCode.COMMENT_UPDATE_FAILED);
        comment = this.getById(commentId);
        if (isUpdateStatus && oldStatus == CommentStatus.PENDING
                && (comment.getStatus() == CommentStatus.PUBLISHED || comment.getStatus() == CommentStatus.REJECTED)) {
            createAuditResultNotification(comment, comment.getStatus());
            if (comment.getStatus() == CommentStatus.PUBLISHED) {
                createInteractionNotification(comment);
            }
        }
        return commentConvert.toVo(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        Comment comment = this.getById(commentId);
        BusinessAsserts.check(comment == null, ErrorCode.COMMENT_NOT_EXIST);
        BusinessAsserts.check(!this.removeById(commentId), ErrorCode.COMMENT_NOT_EXIST);
    }

    @Override
    public CommentVo getComment(Long commentId) {
        Comment comment = this.getById(commentId);
        BusinessAsserts.check(comment == null, ErrorCode.COMMENT_NOT_EXIST);
        return commentConvert.toVo(comment);
    }

    @Override
    public PageResult<CommentVo> pageQueryByPost(CommentPageQueryByPostDto dto) {
        Page<Comment> commentPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.eq(Comment::getPostId, dto.getPostId());
        Page<Comment> page = this.page(commentPage, queryWrapper);
        List<CommentVo> list = commentConvert.toVoList(page.getRecords());
        return new PageResult<>(
                list,
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getCurrent() == 1,
                page.getCurrent() == page.getPages(),
                page.hasPrevious(),
                page.hasNext()
        );
    }

    @Override
    public PageResult<CommentVo> pageQueryByUser(CommentPageQueryByUserDto dto) {
        Page<Comment> commentPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.eq(Comment::getUserId, dto.getUserId());
        return buildPageResult(commentPage, queryWrapper);
    }

    @Override
    public PageResult<CommentVo> pageQueryReply(CommentReplyPageQueryDto dto) {
        Page<Comment> commentPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper
                .eq(Comment::getParentId, dto.getParentId())
                .eq(Comment::getPostId, dto.getPostId())
                .eq(Comment::getStatus, CommentStatus.PUBLISHED);
        return buildPageResult(commentPage, queryWrapper);
    }

    @Override
    public PageResult<CommentVo> pageQueryPending(CommentPendingPageQueryDto dto) {
        Page<Comment> commentPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.eq(Comment::getStatus, CommentStatus.PENDING);
        return buildPageResult(commentPage, queryWrapper);
    }

    @NonNull
    private PageResult<CommentVo> buildPageResult(Page<Comment> commentPage, LambdaQueryWrapper<Comment> queryWrapper) {
        Page<Comment> page = this.page(commentPage, queryWrapper);
        List<CommentVo> list = commentConvert.toVoList(page.getRecords());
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
    public void auditComment(CommentAuditDto dto) {
        BusinessAsserts.check(dto.getStatus() != CommentStatus.PUBLISHED && dto.getStatus() != CommentStatus.REJECTED, ErrorCode.COMMENT_INVALID_AUDIT_STATUS);
        Comment comment = this.getById(dto.getCommentId());
        BusinessAsserts.check(comment == null, ErrorCode.COMMENT_NOT_EXIST);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Comment::getStatus, dto.getStatus())
                .eq(Comment::getId, dto.getCommentId())
                .eq(Comment::getStatus, CommentStatus.PENDING)
                .update(), ErrorCode.COMMENT_AUDIT_NOT_SUPPORT);
        createAuditResultNotification(comment, dto.getStatus());
        if (dto.getStatus() == CommentStatus.PUBLISHED) {
            createInteractionNotification(comment);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAuditComment(Collection<CommentAuditDto> dto) {
        BusinessAsserts.check(dto == null || dto.isEmpty(), ErrorCode.COMMENT_AUDIT_COLLECTION_EMPTY);
        ArrayList<CommentAuditDto> auditDistinctList = CollUtil.distinct(dto);
        Collection<CommentAuditDto> auditList = CollUtil.filterNew(
                auditDistinctList,
                item -> item != null && item.getCommentId() != null && (item.getStatus() == CommentStatus.PUBLISHED || item.getStatus() == CommentStatus.REJECTED));
        // 没有有效审核数据，直接返回
        if (auditList.isEmpty()) {
            return;
        }
        // 使用 Map 保证 commentId 唯一，同时保留审核顺序
        Map<Long, CommentAuditDto> auditMap = new LinkedHashMap<>();
        for (CommentAuditDto auditDto : auditList) {
            BusinessAsserts.check(auditMap.putIfAbsent(auditDto.getCommentId(), auditDto) != null, ErrorCode.COMMENT_INVALID_AUDIT_STATUS);
        }
        // 批量查询评论
        List<Long> commentIds = new ArrayList<>(auditMap.keySet());
        List<Comment> comments = this.listByIds(commentIds);
        // 转换为 Map
        Map<Long, Comment> commentMap = comments.stream()
                .collect(Collectors.toMap(Comment::getId, Function.identity()));
        // 检查评论是否全部存在
        BusinessAsserts.check(commentMap.size() != commentIds.size(), ErrorCode.COMMENT_NOT_EXIST);
        // 批量审核
        for (CommentAuditDto auditDto : auditMap.values()) {
            Comment comment = commentMap.get(auditDto.getCommentId());
            BusinessAsserts.check(!this.lambdaUpdate()
                            .set(Comment::getStatus, auditDto.getStatus())
                            .eq(Comment::getId, auditDto.getCommentId())
                            .eq(Comment::getStatus, CommentStatus.PENDING)
                            .update(), ErrorCode.COMMENT_INVALID_AUDIT_STATUS);
            // 创建审核结果通知
            createAuditResultNotification(comment, auditDto.getStatus());
            // 审核通过后，创建互动通知
            if (auditDto.getStatus() == CommentStatus.PUBLISHED) {
                createInteractionNotification(comment);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementStatCount(Long commentId, CommentStatType type) {
        Preconditions.checkNotNull(commentId, "评论Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        BusinessAsserts.check(
                this.getBaseMapper().incrementStatCount(commentId, type) == 0,
                ErrorCode.COMMENT_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decrementStatCount(Long commentId, CommentStatType type) {
        Preconditions.checkNotNull(commentId, "评论Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        BusinessAsserts.check(
                this.getBaseMapper().decrementStatCount(commentId, type) == 0,
                ErrorCode.COMMENT_NOT_EXIST);
    }

    /**
     * 创建评论互动通知
     * @param comment 评论
     */
    private void createInteractionNotification(Comment comment) {
        Long receiverId;
        Long targetId;
        NotificationType type;
        NotificationTargetType targetType;
        String title;
        String content;
        if (comment.getParentId() != null && comment.getParentId() > 0) {
            receiverId = comment.getReplyUserId();
            if (receiverId == null) {
                return;
            }
            targetId = comment.getParentId();
            type = NotificationType.REPLY;
            targetType = NotificationTargetType.COMMENT;
            title = "收到新的回复";
            content = "有人回复了你的评论";
        } else {
            Post post = postService.getById(comment.getPostId());
            BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
            receiverId = post.getUserId();
            targetId = post.getId();
            type = NotificationType.COMMENT;
            targetType = NotificationTargetType.POST;
            title = "收到新的评论";
            content = "有人评论了你的帖子。";
        }
        if (receiverId == null || receiverId.equals(comment.getUserId())) {
            return;
        }
        notificationService.createNotification(NotificationCreateDto.builder()
                        .receiverId(receiverId)
                        .senderId(comment.getUserId())
                        .type(type)
                        .targetType(targetType)
                        .targetId(targetId)
                        .postId(comment.getPostId())
                        .title(title)
                        .content(content)
                .build());
    }

    /**
     * 创建系统通知
     * @param receiverId 接收者Id
     * @param commentId 评论Id
     * @param postId 帖子Id
     * @param title 通知标题
     * @param content 通知内容
     */
    private void createSystemNotification(Long receiverId, Long commentId, Long postId, String title, String content) {
        if (receiverId == null) {
            return;
        }
        notificationService.createNotification(NotificationCreateDto.builder()
                        .receiverId(receiverId)
                        .type(NotificationType.SYSTEM)
                        .targetType(NotificationTargetType.COMMENT)
                        .targetId(commentId)
                        .postId(postId)
                        .title(title)
                        .content(content)
                .build());
    }

    /**
     * 创建评论审核结果通知
     * @param comment 评论
     * @param status 审核状态
     */
    private void createAuditResultNotification(Comment comment, CommentStatus status) {
        boolean approved = status == CommentStatus.PUBLISHED;
        createSystemNotification(comment.getUserId(), comment.getId(), comment.getPostId(),
                approved ? "评论审核通过" : "评论审核未通过",
                approved ? "你的评论已通过审核" : "你的评论未通过审核");
    }
}




