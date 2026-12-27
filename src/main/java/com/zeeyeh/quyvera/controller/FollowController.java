package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.follow.FollowPageQueryDto;
import com.zeeyeh.quyvera.model.vo.FollowUserVo;
import com.zeeyeh.quyvera.service.FollowService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/12/27 20:59
 */
@RestController
@RequestMapping("/api/follows")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @PostMapping("/{fuid}")
    public void follow(@PathVariable("fuid") Long followUserId) {
        followService.follow(followUserId);
    }

    @PostMapping("/{fuid}/cancel")
    public void unfollow(@PathVariable("fuid") Long followUserId) {
        followService.unfollow(followUserId);
    }

    @GetMapping("/{fuid}/status")
    public boolean isFollowing(@PathVariable("fuid") Long followUserId) {
        return followService.isFollowing(followUserId);
    }

    @GetMapping("/{uid}/following/count")
    public Long getFollowCount(@PathVariable("uid") Long userId) {
        return followService.getFollowCount(userId);
    }

    @GetMapping("/{uid}/followers/count")
    public Long getFollowerCount(@PathVariable("uid") Long userId) {
        return followService.getFollowerCount(userId);
    }

    @GetMapping("/{uid}/following")
    public PageResult<FollowUserVo> pageFollowing(@PathVariable("uid") Long userId, @Valid @ModelAttribute FollowPageQueryDto dto) {
        dto.setUserId(userId);
        return followService.pageFollowing(dto);
    }

    @GetMapping("/{uid}/followers")
    public PageResult<FollowUserVo> pageFollowers(@PathVariable("uid") Long userId, @Valid @ModelAttribute FollowPageQueryDto dto) {
        dto.setUserId(userId);
        return followService.pageFollowers(dto);
    }

    @GetMapping("/{uid}/mutual")
    public boolean isMutualFollowing(@PathVariable("uid") Long userId) {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        return followService.isMutualFollowing(currentUserId, userId);
    }

    @GetMapping("/{uid}/mutual/{tuid}")
    public boolean isMutualFollowing(@PathVariable("uid") Long userId, @PathVariable("tuid") Long targetUserId) {
        return followService.isMutualFollowing(userId, targetUserId);
    }
}
