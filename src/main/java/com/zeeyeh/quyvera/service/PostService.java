package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.dto.post.*;
import com.zeeyeh.quyvera.model.enums.PostMetaFlagType;
import com.zeeyeh.quyvera.model.enums.PostStatType;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import com.zeeyeh.quyvera.model.vo.PostVo;

import java.util.Collection;

/**
 * 帖子表 Service服务接口
 * @author Qinloren
 * @date  2026-12-24 15:02:22
 */
public interface PostService extends IService<Post> {

    /**
     * 创建帖子
     * @param dto 帖子创建请求参数
     * @return 帖子信息
     */
    PostVo createPost(PostCreateDto dto);

    /**
     * 发布帖子
     * @param dto 帖子发布请求参数
     * @return 帖子信息
     */
    PostVo publishPost(PostPublishDto dto);

    /**
     * 更新帖子
     * @param postId 帖子Id
     * @param dto 帖子更新请求参数
     * @return 更新后帖子信息
     */
    PostVo updatePost(Long postId, PostUpdateDto dto);

    /**
     * 更新帖子状态
     * @param postId 帖子Id
     * @param status 状态
     * @return 更新后帖子信息
     */
    PostVo updateStatus(Long postId, PostStatus status);

    /**
     * 删除帖子
     * @param postId 帖子Id
     */
    void deletePost(Long postId);

    /**
     * 获取帖子详情
     * @param postId 帖子Id
     * @return 帖子信息
     */
    PostVo getPost(Long postId);

    /**
     * 分页查询帖子列表
     * @param dto 帖子分页查询参数
     * @return 帖子分页列表
     */
    PageResult<PostVo> pageQuery(PostPageQueryDto dto);

    /**
     * 帖子搜索分页查询
     * @param dto 帖子搜索分页查询参数
     * @return 帖子分页列表
     */
    PageResult<PostVo> search(PostSearchPageQueryDto dto);

    /**
     * 增加帖子统计数量
     * @param postId 帖子Id
     * @param type 统计类型
     */
    void incrementStatCount(Long postId, PostStatType type);

    /**
     * 减少帖子统计数量
     * @param postId 帖子Id
     * @param type 统计类型
     */
    void decrementStatCount(Long postId, PostStatType type);

    /**
     * 更新帖子元数据标志
     * @param postId 帖子Id
     * @param type 元数据类型
     * @param enabled 是否启用
     */
    void updateMetaFlag(Long postId, PostMetaFlagType type, Boolean enabled);

    /**
     * 审核帖子
     *
     * @param dto 审核参数
     */
    void auditPost(PostAuditDto dto);

    /**
     * 批量审核帖子
     *
     * @param dto 批量审核参数
     */
    void batchAuditPost(Collection<PostAuditDto> dto);
}
