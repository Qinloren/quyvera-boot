package com.zeeyeh.quyvera.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.zeeyeh.quyvera.model.domain.Follow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 关注表 Mapper接口
 * @author Qinloren
 * @date 2026-12-27 14:30:40
 */
@Mapper
public interface FollowMapper extends MPJBaseMapper<Follow> {

    int saveFollow(@Param("follow") Follow follow);

//    Page<UserVo> pageFollowing(Page<UserVo> page, @Param("userId") Long userId);
}




