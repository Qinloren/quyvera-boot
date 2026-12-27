package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.zeeyeh.quyvera.convert.CommentConvert;
import com.zeeyeh.quyvera.mapper.CommentMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Comment;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.comment.*;
import com.zeeyeh.quyvera.model.enums.CommentStatType;
import com.zeeyeh.quyvera.model.enums.CommentStatus;
import com.zeeyeh.quyvera.model.vo.CommentVo;
import com.zeeyeh.quyvera.service.CommentService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 评论表 Service服务接口实现
* @author Qinloren
* @date  2026-12-26 17:19:19
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final CommentConvert commentConvert;
    private final Snowflake snowflake;

    public CommentServiceImpl(CommentConvert commentConvert, Snowflake snowflake) {
        this.commentConvert = commentConvert;
        this.snowflake = snowflake;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVo createComment(CommentCreateDto dto) {
        Comment comment = commentConvert.toEntity(dto);
        comment.setId(snowflake.nextId());
        comment.setCreateTime(OffsetDateTime.now());
        comment.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(comment), ErrorCode.COMMENT_CREATE_FAILED);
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
        commentPage.addOrder(OrderItem.asc(dto.getSort()));
        Page<Comment> page = this.lambdaQuery()
                .eq(Comment::getPostId, dto.getPostId())
                .page(commentPage);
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
        commentPage.addOrder(OrderItem.asc(dto.getSort()));
        Page<Comment> page = this.lambdaQuery()
                .eq(Comment::getUserId, dto.getUserId())
                .page(commentPage);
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
    public PageResult<CommentVo> pageQueryReply(CommentReplyPageQueryDto dto) {
        Page<Comment> commentPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        commentPage.addOrder(OrderItem.asc(dto.getSort()));
        Page<Comment> page = this.lambdaQuery()
                .eq(Comment::getParentId, dto.getParentId())
                .eq(Comment::getPostId, dto.getPostId())
                .eq(Comment::getStatus, CommentStatus.PUBLISHED)
                .page(commentPage);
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
    public PageResult<CommentVo> pageQueryPending(CommentPendingPageQueryDto dto) {
        Page<Comment> commentPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        commentPage.addOrder(OrderItem.asc(dto.getSort()));
        Page<Comment> page = this.lambdaQuery()
                .eq(Comment::getStatus, CommentStatus.PENDING)
                .page(commentPage);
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
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Comment::getStatus, dto.getStatus())
                .eq(Comment::getId, dto.getCommentId())
                .eq(Comment::getStatus, CommentStatus.PENDING)
                .update(), ErrorCode.COMMENT_AUDIT_NOT_SUPPORT);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAuditComment(Collection<CommentAuditDto> dto) {
        BusinessAsserts.check(dto == null || dto.isEmpty(), ErrorCode.COMMENT_AUDIT_COLLECTION_EMPTY);
        ArrayList<CommentAuditDto> auditDistinctList = CollUtil.distinct(dto);
        Collection<CommentAuditDto> auditList = CollUtil.filterNew(auditDistinctList, item -> item != null && item.getCommentId() != null && (item.getStatus() == CommentStatus.PUBLISHED || item.getStatus() == CommentStatus.REJECTED));
        for (CommentAuditDto auditDto : auditList) {
            BusinessAsserts.check(!this.lambdaUpdate()
                    .set(Comment::getStatus, auditDto.getStatus())
                    .eq(Comment::getId, auditDto.getCommentId())
                    .eq(Comment::getStatus, CommentStatus.PENDING)
                    .update(),ErrorCode.COMMENT_INVALID_AUDIT_STATUS);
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
}




