package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.ref.PostTypeRef;
import com.zeeyeh.quyvera.model.dto.post.PostTypeCreateDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypePageQueryDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeUpdateDto;
import com.zeeyeh.quyvera.model.vo.PostTypeVo;
import com.zeeyeh.quyvera.service.PostTypeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/12/26 15:43
 */
@RestController
@RequestMapping("/api/post-types")
public class PostTypeController {

    private final PostTypeService postTypeService;

    public PostTypeController(PostTypeService postTypeService) {
        this.postTypeService = postTypeService;
    }

    @PostMapping
    public PostTypeVo createPostType(PostTypeCreateDto dto) {
        return postTypeService.createPostType(dto);
    }

    @PostMapping("/{ptid}/update")
    public PostTypeVo updatePostType(@PathVariable("ptid") Long postTypeId, @Valid @RequestBody PostTypeUpdateDto dto) {
        return postTypeService.updatePostType(postTypeId, dto);
    }

    @PostMapping("/{ptid}/delete")
    public void deletePostType(@PathVariable("ptid") Long postTypeId) {
        postTypeService.deletePostType(postTypeId);
    }

    @GetMapping
    public PageResult<PostTypeVo> pageQuery(@Valid @ModelAttribute PostTypePageQueryDto dto) {
        return postTypeService.pageQuery(dto);
    }

    @GetMapping("/{raw}")
    public PostTypeVo detail(@PathVariable String raw) {
        return postTypeService.getPostType(PostTypeRef.parse(raw));
    }

    @GetMapping("/enabled")
    public PageResult<PostTypeVo> pageQueryEnabled(@Valid @ModelAttribute PostTypeEnabledPageQueryDto dto) {
        return postTypeService.pageQueryEnabled(dto);
    }

    @PostMapping("/{ptid}/enable")
    public void enablePostType(@PathVariable("ptid") Long postTypeId) {
        postTypeService.enablePostType(postTypeId);
    }

    @PostMapping("/{ptid}/disable")
    public void disablePostType(@PathVariable("ptid") Long postTypeId) {
        postTypeService.disablePostType(postTypeId);
    }
}
