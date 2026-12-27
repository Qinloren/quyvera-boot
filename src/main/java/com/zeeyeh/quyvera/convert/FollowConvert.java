package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Follow;
import com.zeeyeh.quyvera.model.vo.FollowVo;

import java.util.List;

/**
 * 关注转换器接口
 * @author Qinloren
 * @date 2026/12/27 14:47
 */
public interface FollowConvert {

    /**
     * 将关注数据库实体对象转换为关注响应对象
     * @param follow 关注数据库实体对象
     * @return 关注响应对象
     */
    FollowVo toVo(Follow follow);

    /**
     * 将关注数据库实体对象列表转换为关注响应对象列表
     * @param follows 关注数据库实体对象列表
     * @return 关注响应对象列表
     */
    List<FollowVo> toVoList(List<Follow> follows);
}
