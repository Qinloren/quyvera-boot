package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.Comment;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.comment.*;
import com.zeeyeh.quyvera.model.enums.CommentStatType;
import com.zeeyeh.quyvera.model.vo.CommentVo;

import java.util.Collection;

/**
 * 评论表 Service服务接口
 * @author Qinloren
 * @date 2026-12-26 17:19:19
 */
public interface CommentService extends IService<Comment> {

    /**
     * 创建评论
     * @param dto 评论创建请求参数
     * @return 评论信息
     */
    CommentVo createComment(CommentCreateDto dto);

    /**
     * 发布评论
     * @param dto 评论发布参数
     * @return 评论信息
     */
    CommentVo publishComment(CommentPublishDto dto);

    /**
     * 更新评论
     * @param commentId 评论Id
     * @param dto 评论更新参数
     * @return 更新后评论信息
     */
    CommentVo updateComment(Long commentId, CommentUpdateDto dto);

    /**
     * 删除评论
     * @param commentId 评论Id
     */
    void deleteComment(Long commentId);

    /**
     * 获取评论详情
     * @param commentId 评论Id
     * @return 评论信息
     */
    CommentVo getComment(Long commentId);

    /**
     * 分页查询文章评论列表
     * @param dto 分页查询参数
     * @return 评论列表
     */
    PageResult<CommentVo> pageQueryByPost(CommentPageQueryByPostDto dto);

    /**
     * 分页查询用户发表的评论列表
     * @param dto 分页查询参数
     * @return 评论列表
     */
    PageResult<CommentVo> pageQueryByUser(CommentPageQueryByUserDto dto);

    /**
     * 分页查询评论的回复列表请求参数
     * @param dto 评论的回复列表
     * @return 评论列表
     */
    PageResult<CommentVo> pageQueryReply(CommentReplyPageQueryDto dto);

    /**
     * 分页查询待审核的评论列表
     * @param dto 分页查询条件
     * @return 待审核评论列表
     */
    PageResult<CommentVo> pageQueryPending(CommentPendingPageQueryDto dto);

    /**
     * 审核评论
     * @param dto 评论审核请求参数
     */
    void auditComment(CommentAuditDto dto);

    /**
     * 批量审核评论
     * @param dto 评论审核请求参数集合
     */
    void batchAuditComment(Collection<CommentAuditDto> dto);

    /**
     * 增加评论统计数量
     * @param commentId 评论Id
     * @param type 统计类型
     */
    void incrementStatCount(Long commentId, CommentStatType type);

    /**
     * 减少评论统计数量
     * @param commentId 评论Id
     * @param type 统计类型
     */
    void decrementStatCount(Long commentId, CommentStatType type);
}
