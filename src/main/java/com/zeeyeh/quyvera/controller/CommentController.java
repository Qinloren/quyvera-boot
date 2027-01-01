package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.comment.*;
import com.zeeyeh.quyvera.model.vo.CommentVo;
import com.zeeyeh.quyvera.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author Qinloren
 * @date 2026/12/26 20:49
 */
@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public CommentVo create(@Valid @RequestBody CommentCreateDto dto) {
        return commentService.createComment(dto);
    }

    @PostMapping("/publish")
    public CommentVo publish(@Valid @RequestBody CommentPublishDto dto) {
        return commentService.publishComment(dto);
    }

    @PostMapping("/{cid}/update")
    public CommentVo update(@PathVariable("cid") Long commentId, @Valid @RequestBody CommentUpdateDto dto) {
        return commentService.updateComment(commentId, dto);
    }

    @PostMapping("/{cid}/delete")
    public void delete(@PathVariable("cid") Long commentId) {
        commentService.deleteComment(commentId);
    }

    @PreAuthorize("hasAuthority('comment:audit')")
    @PostMapping("/audit")
    public void audit(@Valid @RequestBody CommentAuditDto dto) {
        commentService.auditComment(dto);
    }

    @PreAuthorize("hasAuthority('comment:audit')")
    @PostMapping("/batch-audit")
    public void batchAudit(@Valid @RequestBody Collection<@Valid CommentAuditDto> dto) {
        commentService.batchAuditComment(dto);
    }

    @GetMapping("/{cid}")
    public CommentVo detail(@PathVariable("cid") Long commentId) {
        return commentService.getComment(commentId);
    }

    @GetMapping("/post/page")
    public PageResult<CommentVo> pageQueryByPost(@Valid @ModelAttribute CommentPageQueryByPostDto dto) {
        return commentService.pageQueryByPost(dto);
    }

    @GetMapping("/user/page")
    public PageResult<CommentVo> pageQueryByUser(@Valid @ModelAttribute CommentPageQueryByUserDto dto) {
        return commentService.pageQueryByUser(dto);
    }

    @GetMapping("/reply/page")
    public PageResult<CommentVo> pageQueryByReply(@Valid @ModelAttribute CommentReplyPageQueryDto dto) {
        return commentService.pageQueryReply(dto);
    }

    @PreAuthorize("hasAuthority('comment:pending:query')")
    @GetMapping("/pending/page")
    public PageResult<CommentVo> pageQueryPending(@Valid @ModelAttribute CommentPendingPageQueryDto dto) {
        return commentService.pageQueryPending(dto);
    }
}
