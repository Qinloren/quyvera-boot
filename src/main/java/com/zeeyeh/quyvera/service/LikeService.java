package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.Like;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.like.LikePageQueryDto;
import com.zeeyeh.quyvera.model.enums.LikeTargetType;
import com.zeeyeh.quyvera.model.vo.LikeVo;

import java.util.Collection;
import java.util.List;

/**
 * 点赞表 Service服务接口
 * @author Qinloren
 * @date  2026-12-26 21:39:45
 */
public interface LikeService extends IService<Like> {

    /**
     * 点赞
     * @param userId 点赞者Id
     * @param type 目标类型
     * @param targetId 目标Id
     */
    void like(Long userId, LikeTargetType type, Long targetId);

    /**
     * 取消点赞
     * @param userId 点赞者Id
     * @param type 目标类型
     * @param targetId 目标Id
     */
    void unlike(Long userId, LikeTargetType type, Long targetId);

    /**
     * 是否点赞
     * @param userId 用户Id
     * @param type 目标类型
     * @param targetId 目标Id
     */
    boolean isLike(Long userId, LikeTargetType type, Long targetId);

    /**
     * 批量校验是否点赞
     * @param userId 用户Id
     * @param type 目标类型
     * @param targetIds 目标Id集合
     * @return 点赞信息列表
     */
    List<LikeVo> batchIsLiked(Long userId, LikeTargetType type, Collection<Long> targetIds);

    /**
     * 获取点赞数量
     * @param type 目标类型
     * @param targetId 目标Id
     * @return 点赞数量
     */
    long countLikes(LikeTargetType type, Long targetId);

    /**
     * 分页查询用户点赞信息列表
     * @param dto 分页查询参数
     * @return 用户点赞信息列表
     */
    PageResult<LikeVo> listUserLikes(LikePageQueryDto dto);
}
