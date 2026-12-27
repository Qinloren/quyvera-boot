package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.Follow;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.follow.FollowPageQueryDto;
import com.zeeyeh.quyvera.model.vo.FollowUserVo;

/**
 * 关注表 Service服务接口
* @author Qinloren
* @date 2026-12-27 14:30:40
*/
public interface FollowService extends IService<Follow> {

    /**
     * 关注
     * @param followUserId 被关注用户Id
     */
    void follow(Long followUserId);

    /**
     * 取消关注
     * @param followUserId 被关注用户Id
     */
    void unfollow(Long followUserId);

    /**
     * 判断是否关注了该用户
     * @param followUserId 被关注用户Id
     */
    boolean isFollowing(Long followUserId);

    /**
     * 获取关注数量
     * @param userId 用户Id
     * @return 关注数量
     */
    long getFollowCount(Long userId);

    /**
     * 获取关注者数量
     * @param userId 用户Id
     * @return 关注者数量
     */
    long getFollowerCount(Long userId);

    /**
     * 分页查询关注的用户
     * @param dto 分页查询参数
     * @return 关注的用户列表
     */
    PageResult<FollowUserVo> pageFollowing(FollowPageQueryDto dto);

    /**
     * 分页查询关注者
     * @param dto 分页查询参数
     * @return 关注者列表
     */
    PageResult<FollowUserVo> pageFollowers(FollowPageQueryDto dto);

    /**
     * 判断两个用户是否互相关注
     * @param userId 用户Id
     * @param targetUserId 被关注用户Id
     * @return 是否互相关注
     */
    boolean isMutualFollowing(Long userId, Long targetUserId);
}
