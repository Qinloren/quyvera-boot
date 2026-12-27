package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.favorite.FavoriteBatchQueryDto;
import com.zeeyeh.quyvera.model.dto.favorite.FavoriteCreateDto;
import com.zeeyeh.quyvera.model.dto.favorite.FavoritePageQueryDto;
import com.zeeyeh.quyvera.model.dto.favorite.FavoriteStatusQueryDto;
import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import com.zeeyeh.quyvera.model.vo.FavoriteVo;
import com.zeeyeh.quyvera.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/12/27 14:34
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping
    public void favorite(@Valid @RequestBody FavoriteCreateDto dto) {
        favoriteService.favorite(dto.getUserId(), dto.getTargetType(), dto.getTargetId());
    }

    @PostMapping("/cancel")
    public void unfavorite(@Valid @RequestBody FavoriteCreateDto dto) {
        favoriteService.unfavorite(dto.getUserId(), dto.getTargetType(), dto.getTargetId());
    }

    @PostMapping("/batch/is-favorited")
    public List<FavoriteVo> batchIsFavorite(@Valid @RequestBody FavoriteBatchQueryDto dto) {
        return favoriteService.batchIsFavorite(dto.getUserId(), dto.getTargetType(), dto.getTargetIds());
    }

    @GetMapping("/status")
    public boolean isFavorite(@Valid @ModelAttribute FavoriteStatusQueryDto dto) {
        return favoriteService.isFavorite(dto.getUserId(), dto.getTargetType(), dto.getTargetId());
    }

    @GetMapping("/count")
    public long countFavorites(@RequestParam Long targetId, @RequestParam FavoriteTargetType type) {
        return favoriteService.countFavorites(type, targetId);
    }

    @GetMapping("/user")
    public PageResult<FavoriteVo> listUserFavorite(@Valid @ModelAttribute FavoritePageQueryDto dto) {
        return favoriteService.listUserFavorites(dto);
    }
}
