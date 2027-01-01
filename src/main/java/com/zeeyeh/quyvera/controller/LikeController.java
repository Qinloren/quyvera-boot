package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.like.LikeBatchQueryDto;
import com.zeeyeh.quyvera.model.dto.like.LikeCreateDto;
import com.zeeyeh.quyvera.model.dto.like.LikePageQueryDto;
import com.zeeyeh.quyvera.model.dto.like.LikeStatusQueryDto;
import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import com.zeeyeh.quyvera.model.vo.LikeVo;
import com.zeeyeh.quyvera.service.LikeService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/12/26 22:32
 */
@RestController
@RequestMapping("/api/likes")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping
    public void like(@Valid @RequestBody LikeCreateDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        likeService.like(userId, dto.getTargetType(), dto.getTargetId());
    }

    @PostMapping("/cancel")
    public void unlike(@Valid @RequestBody LikeCreateDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        likeService.unlike(userId, dto.getTargetType(), dto.getTargetId());
    }

    @PostMapping("/batch/is-liked")
    public List<LikeVo> batchIsLiked(@Valid @RequestBody LikeBatchQueryDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return likeService.batchIsLiked(userId, dto.getTargetType(), dto.getTargetIds());
    }

    @GetMapping("/status")
    public boolean isLiked(@Valid @ModelAttribute LikeStatusQueryDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return likeService.isLike(userId, dto.getTargetType(), dto.getTargetId());
    }

    @GetMapping("/count")
    public long countLikes(@RequestParam Long targetId, @RequestParam LikeTargetType type) {
        return likeService.countLikes(type, targetId);
    }

    @GetMapping("/user")
    public PageResult<LikeVo> listUserLikes(@Valid @ModelAttribute LikePageQueryDto dto) {
        return likeService.listUserLikes(dto);
    }
}
