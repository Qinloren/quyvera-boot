package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.FavoriteConvert;
import com.zeeyeh.quyvera.mapper.FavoriteMapper;
import com.zeeyeh.quyvera.model.domain.Favorite;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.favorite.FavoritePageQueryDto;
import com.zeeyeh.quyvera.model.enums.CommentStatType;
import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import com.zeeyeh.quyvera.model.enums.PostStatType;
import com.zeeyeh.quyvera.model.vo.FavoriteVo;
import com.zeeyeh.quyvera.service.CommentService;
import com.zeeyeh.quyvera.service.FavoriteService;
import com.zeeyeh.quyvera.service.PostService;
import com.zeeyeh.quyvera.util.query.SortQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 收藏表 Service服务接口实现
* @author Qinloren
* @date 2026-12-27 13:48:06
*/
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final Snowflake snowflake;
    private final PostService postService;
    private final CommentService commentService;
    private final FavoriteConvert favoriteConvert;
    private final Map<String, SFunction<Favorite, ?>> sortFields = Map.of(
            "createTime", Favorite::getCreateTime
    );

    public FavoriteServiceImpl(Snowflake snowflake, PostService postService, CommentService commentService, FavoriteConvert favoriteConvert) {
        this.snowflake = snowflake;
        this.postService = postService;
        this.commentService = commentService;
        this.favoriteConvert = favoriteConvert;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favorite(Long userId, FavoriteTargetType type, Long targetId) {
        Favorite favorite = new Favorite();
        favorite.setId(snowflake.nextId());
        favorite.setUserId(userId);
        favorite.setTargetType(type);
        favorite.setTargetId(targetId);
        favorite.setCreateTime(OffsetDateTime.now());
        if (this.getBaseMapper().saveFavorite(favorite) == 0) {
            return;
        }
        switch (type) {
            case POST -> postService.incrementStatCount(targetId, PostStatType.FAVORITE);
            case COMMENT -> commentService.incrementStatCount(targetId, CommentStatType.FAVORITE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavorite(Long userId, FavoriteTargetType type, Long targetId) {
        if (!this.lambdaUpdate()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId)
                .remove()) {
            return;
        }
        switch (type) {
            case POST -> postService.decrementStatCount(targetId, PostStatType.FAVORITE);
            case COMMENT -> commentService.decrementStatCount(targetId, CommentStatType.FAVORITE);
        }
    }

    @Override
    public boolean isFavorite(Long userId, FavoriteTargetType type, Long targetId) {
        return this.lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId)
                .count() > 0;
    }

    @Override
    public List<FavoriteVo> batchIsFavorite(Long userId, FavoriteTargetType type, Collection<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return List.of();
        }
        List<Favorite> favorites = this.lambdaQuery()
                .select(Favorite::getId, Favorite::getUserId, Favorite::getTargetType, Favorite::getTargetId, Favorite::getCreateTime)
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .in(Favorite::getTargetId, targetIds)
                .list();
        return favoriteConvert.toVoList(favorites);
    }

    @Override
    public long countFavorites(FavoriteTargetType type, Long targetId) {
        return this.lambdaQuery()
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId)
                .count();
    }

    @Override
    public PageResult<FavoriteVo> listUserFavorites(FavoritePageQueryDto dto) {
        Page<Favorite> favoritePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.eq(Favorite::getUserId, dto.getUserId())
                .eq(dto.getTargetType() != null, Favorite::getTargetType, dto.getTargetType());
        Page<Favorite> page = this.page(favoritePage, queryWrapper);
        List<FavoriteVo> list = favoriteConvert.toVoList(page.getRecords());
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
}




