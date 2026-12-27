package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.PostType;
import com.zeeyeh.quyvera.model.domain.ref.PostTypeRef;
import com.zeeyeh.quyvera.model.dto.post.PostTypeCreateDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypePageQueryDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeUpdateDto;
import com.zeeyeh.quyvera.model.vo.PostTypeVo;

/**
 * 帖子类型表 service服务接口
 * @author Qinloren
 * @date  2026-12-26 12:30:19
 */
public interface PostTypeService extends IService<PostType> {

    /**
     * 创建帖子类型
     * @param dto 帖子类型创建参数
     * @return 帖子类型信息
     */
    PostTypeVo createPostType(PostTypeCreateDto dto);

    /**
     * 更新帖子类型
     * @param dto 帖子类型更新参数
     * @return 更新后帖子类型信息
     */
    PostTypeVo updatePostType(Long postTypeId, PostTypeUpdateDto dto);

    /**
     * 删除帖子类型
     * @param postTypeId 帖子类型Id
     */
    void deletePostType(Long postTypeId);

    /**
     * 获取帖子类型
     * @param ref 帖子类型标识
     * @return 帖子类型信息
     */
    PostTypeVo getPostType(PostTypeRef ref);

    /**
     * 获取帖子类型Id
      * @param ref 帖子类型标识
     * @return 帖子类型Id
     */
    Long requirePostTypeId(PostTypeRef ref);

    /**
     * 分页查询帖子类型列表
     * @param dto 分页查询参数
     * @return 帖子类型列表
     */
    PageResult<PostTypeVo> pageQuery(PostTypePageQueryDto dto);

    /**
     * 分页查询启用帖子列表
     * @param dto 分页查询参数
     * @return 帖子类型列表
     */
    PageResult<PostTypeVo> pageQueryEnabled(PostTypeEnabledPageQueryDto dto);

    /**
     * 启用帖子类型
     * @param postTypeId 帖子类型Id
     */
    void enablePostType(Long postTypeId);

    /**
     * 禁用帖子类型
     * @param postTypeId 帖子类型Id
     */
    void disablePostType(Long postTypeId);

    /**
     * 检查帖子类型是否可用
     * @param code 帖子类型编码
     * @return 是否可用
     */
    boolean existByCode(String code);
}
