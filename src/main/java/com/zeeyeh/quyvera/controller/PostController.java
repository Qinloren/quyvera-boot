package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.post.*;
import com.zeeyeh.quyvera.model.enums.PostMetaFlagType;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import com.zeeyeh.quyvera.model.vo.PostVo;
import com.zeeyeh.quyvera.service.PostService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/12/26 15:31
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public PostVo createPost(@Valid @RequestBody PostCreateDto dto) {
        return postService.createPost(dto);
    }

    @PostMapping("/publish")
    public PostVo publishPost(@Valid @RequestBody PostPublishDto dto) {
        return postService.publishPost(dto);
    }

    @PostMapping("/{pid}/update")
    public PostVo updatePost(@PathVariable("pid") Long postId, @Valid @RequestBody PostUpdateDto dto) {
        return postService.updatePost(postId, dto);
    }

    @PostMapping("/{pid}/deletion")
    public void deletePost(@PathVariable("pid") Long postId) {
        postService.deletePost(postId);
    }

    @PreAuthorize("hasAuthority('post:status:update')")
    @PostMapping("/{pid}/status")
    public PostVo updatePost(@PathVariable("pid") Long postId, @Valid PostStatus status) {
        return postService.updateStatus(postId, status);
    }

    @PreAuthorize("hasAuthority('post:flag:update')")
    @PostMapping("/{pid}/flags/{type}")
    public void updatePost(@PathVariable("pid") Long postId, @PathVariable PostMetaFlagType type, @Valid Boolean status) {
        postService.updateMetaFlag(postId, type, status);
    }

    @GetMapping("/{pid}")
    public PostVo detail(@PathVariable("pid") Long postId) {
        return postService.getPost(postId);
    }

    @GetMapping
    public PageResult<PostVo> queryPage(@Valid @ModelAttribute PostPageQueryDto dto) {
        return postService.pageQuery(dto);
    }

    @GetMapping("/search")
    public PageResult<PostVo> queryPage(@Valid @ModelAttribute PostSearchPageQueryDto dto) {
        return postService.search(dto);
    }
}
