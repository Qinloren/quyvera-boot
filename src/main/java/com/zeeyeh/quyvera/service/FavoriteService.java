package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.Favorite;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.favorite.FavoritePageQueryDto;
import com.zeeyeh.quyvera.model.enums.FavoriteTargetType;
import com.zeeyeh.quyvera.model.vo.FavoriteVo;

import java.util.Collection;
import java.util.List;

/**
 * 收藏表 Service服务接口
* @author Qinloren
* @date 2026-12-27 13:48:06
*/
public interface FavoriteService extends IService<Favorite> {

    /**
     * 收藏
     * @param userId 收藏者Id
     * @param type 目标类型
     * @param targetId 目标Id
     */
    void favorite(Long userId, FavoriteTargetType type, Long targetId);

    /**
     * 取消收藏
     * @param userId 收藏者Id
     * @param type 目标类型
     * @param targetId 目标Id
     */
    void unfavorite(Long userId, FavoriteTargetType type, Long targetId);

    /**
     * 校验是否收藏
     * @param userId 用户Id
     * @param type 目标类型
     * @param targetId 目标Id
     * @return 是否收藏
     */
    boolean isFavorite(Long userId, FavoriteTargetType type, Long targetId);

    /**
     * 批量校验是否收藏
     * @param userId 用户Id
     * @param type 目标类型
     * @param targetIds 目标Id集合
     * @return 收藏信息列表
     */
    List<FavoriteVo> batchIsFavorite(Long userId, FavoriteTargetType type, Collection<Long> targetIds);

    /**
     * 获取收藏数量
     * @param type 目标类型
     * @param targetId 目标Id
     * @return 收藏数量
     */
    long countFavorites(FavoriteTargetType type, Long targetId);

    /**
     * 分页查询用户收藏信息列表
     * @param dto 分页查询参数
     * @return 用户收藏信息列表
     */
    PageResult<FavoriteVo> listUserFavorites(FavoritePageQueryDto dto);
}
