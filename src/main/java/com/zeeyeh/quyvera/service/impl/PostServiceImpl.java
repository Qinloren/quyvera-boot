package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.zeeyeh.quyvera.convert.PostConvert;
import com.zeeyeh.quyvera.mapper.PostMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Post;
import com.zeeyeh.quyvera.model.dto.post.*;
import com.zeeyeh.quyvera.model.enums.PostMetaFlagType;
import com.zeeyeh.quyvera.model.enums.PostStatType;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import com.zeeyeh.quyvera.model.vo.PostVo;
import com.zeeyeh.quyvera.service.PostService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 帖子表 Service服务接口实现
 * @author Qinloren
 * @date 2026-12-24 15:02:22
 */
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final PostConvert postConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Post, ?>> sortFields = Map.of(
            "viewCount", Post::getViewCount,
            "likeCount", Post::getLikeCount,
            "commentCount", Post::getCommentCount,
            "favoriteCount", Post::getFavoriteCount,
            "createTime", Post::getCreateTime,
            "updateTime", Post::getUpdateTime
    );

    public PostServiceImpl(PostConvert postConvert, Snowflake snowflake) {
        this.postConvert = postConvert;
        this.snowflake = snowflake;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo createPost(PostCreateDto dto) {
        Post post = postConvert.toEntity(dto);
        post.setId(snowflake.nextId());
        post.setCreateTime(OffsetDateTime.now());
        post.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(post), ErrorCode.POST_CREATE_FAILED);
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo publishPost(PostPublishDto dto) {
        Post post = postConvert.toEntity(dto);
        post.setId(snowflake.nextId());
        post.setStatus(PostStatus.PENDING);
        post.setIsTop(false);
        post.setIsEssence(false);
        post.setIsLocked(false);
        post.setCreateTime(OffsetDateTime.now());
        post.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(post), ErrorCode.POST_PUBLISH_FAILED);
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo updatePost(Long postId, PostUpdateDto dto) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        boolean isUpdateUserId = dto.getUserId() != null && !Objects.equals(post.getUserId(), dto.getUserId());
        boolean isUpdatePlateId = dto.getPlateId() != null && !Objects.equals(post.getPlateId(), dto.getPlateId());
        boolean isUpdateTitle = StrUtil.isNotBlank(dto.getTitle()) && !Objects.equals(post.getTitle(), dto.getTitle());
        boolean isUpdateSummary = StrUtil.isNotBlank(dto.getSummary()) && !Objects.equals(post.getSummary(), dto.getSummary());
        boolean isUpdateContent = StrUtil.isNotBlank(dto.getContent()) && !Objects.equals(post.getContent(), dto.getContent());
        boolean isUpdatePostTypeId = dto.getPostTypeId() != null && !Objects.equals(post.getPostTypeId(), dto.getPostTypeId());
        boolean isUpdateStatus = dto.getStatus() != null && !Objects.equals(post.getStatus(), dto.getStatus());
        boolean isUpdateIsTop = dto.getIsTop() != null && !Objects.equals(post.getIsTop(), dto.getIsTop());
        boolean isUpdateIsEssence = dto.getIsEssence() != null && !Objects.equals(post.getIsEssence(), dto.getIsEssence());
        boolean isUpdateIsLocked = dto.getIsLocked() != null && !Objects.equals(post.getIsLocked(), dto.getIsLocked());
        boolean isUpdateViewCount = dto.getViewCount() != null && !Objects.equals(post.getViewCount(), dto.getViewCount());
        boolean isUpdateLikeCount = dto.getLikeCount() != null && !Objects.equals(post.getLikeCount(), dto.getLikeCount());
        boolean isUpdateCommentCount = dto.getCommentCount() != null && !Objects.equals(post.getCommentCount(), dto.getCommentCount());
        boolean isUpdateFavoriteCount = dto.getFavoriteCount() != null && !Objects.equals(post.getFavoriteCount(), dto.getFavoriteCount());
        if (!isUpdateUserId && !isUpdatePlateId && !isUpdateTitle && !isUpdateSummary && !isUpdateContent && !isUpdatePostTypeId && !isUpdateStatus && !isUpdateIsTop && !isUpdateIsEssence && !isUpdateIsLocked && !isUpdateViewCount && !isUpdateLikeCount && !isUpdateCommentCount && !isUpdateFavoriteCount) {
            return postConvert.toVo(post);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdateUserId, Post::getUserId, dto.getUserId())
                .set(isUpdatePlateId, Post::getPlateId, dto.getPlateId())
                .set(isUpdateTitle, Post::getTitle, dto.getTitle())
                .set(isUpdateSummary, Post::getSummary, dto.getSummary())
                .set(isUpdateContent, Post::getContent, dto.getContent())
                .set(isUpdatePostTypeId, Post::getPostTypeId, dto.getPostTypeId())
                .set(isUpdateStatus, Post::getStatus, dto.getStatus())
                .set(isUpdateIsTop, Post::getIsTop, dto.getIsTop())
                .set(isUpdateIsEssence, Post::getIsEssence, dto.getIsEssence())
                .set(isUpdateIsLocked, Post::getIsLocked, dto.getIsLocked())
                .set(isUpdateViewCount, Post::getViewCount, dto.getViewCount())
                .set(isUpdateLikeCount, Post::getLikeCount, dto.getLikeCount())
                .set(isUpdateCommentCount, Post::getCommentCount, dto.getCommentCount())
                .set(isUpdateFavoriteCount, Post::getFavoriteCount, dto.getFavoriteCount())
                .eq(Post::getId, postId)
                .update(), ErrorCode.POST_UPDATE_FAILED);
        post = this.getById(postId);
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo updateStatus(Long postId, PostStatus status) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Post::getStatus, status)
                .eq(Post::getId, postId)
                .update(), ErrorCode.POST_STATUS_UPDATE_FAILED);
        return postConvert.toVo(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        BusinessAsserts.check(!this.removeById(postId), ErrorCode.POST_DELETE_FAILED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostVo getPost(Long postId) {
        Post post = this.getById(postId);
        BusinessAsserts.check(post == null, ErrorCode.POST_NOT_EXIST);
        this.incrementStatCount(post.getId(), PostStatType.VIEW);
        return postConvert.toVo(post);
    }

    @Override
    public PageResult<PostVo> pageQuery(PostPageQueryDto dto) {
        Page<Post> postPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Post> queryChainWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryChainWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryChainWrapper.eq(dto.getUserId() != null, Post::getUserId, dto.getUserId())
                .eq(dto.getPlateId() != null, Post::getPlateId, dto.getPlateId())
                .like(StrUtil.isNotBlank(dto.getTitle()), Post::getTitle, dto.getTitle())
                .like(StrUtil.isNotBlank(dto.getSummary()), Post::getSummary, dto.getSummary())
                .like(StrUtil.isNotBlank(dto.getContent()), Post::getContent, dto.getContent())
                .eq(dto.getPostTypeId() != null, Post::getPostTypeId, dto.getPostTypeId())
                .eq(dto.getStatus() != null, Post::getStatus, dto.getStatus())
                .eq(dto.getIsTop() != null, Post::getIsTop, dto.getIsTop())
                .eq(dto.getIsEssence() != null, Post::getIsEssence, dto.getIsEssence())
                .eq(dto.getIsLocked() != null, Post::getIsLocked, dto.getIsLocked());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, Post::getCreateTime, dto.getCreateTimeRange());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, Post::getUpdateTime, dto.getUpdateTimeRange());
        return buildPageResult(postPage, queryChainWrapper);
    }

    @Override
    public PageResult<PostVo> search(PostSearchPageQueryDto dto) {
        Page<Post> postPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryWrapper.eq(Post::getStatus, PostStatus.PUBLISHED)
                .eq(dto.getPostTypeId() != null, Post::getPostTypeId, dto.getPostTypeId())
                .like(Post::getTitle, dto.getKey()).or()
                .like(Post::getSummary, dto.getKey()).or()
                .like(Post::getContent, dto.getKey());
        return buildPageResult(postPage, queryWrapper);
    }

    @NonNull
    private PageResult<PostVo> buildPageResult(Page<Post> postPage, LambdaQueryWrapper<Post> queryWrapper) {
        Page<Post> page = this.page(postPage, queryWrapper);
        List<PostVo> list = postConvert.toVoList(page.getRecords());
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementStatCount(Long postId, PostStatType type) {
        Preconditions.checkNotNull(postId, "帖子Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        BusinessAsserts.check(
                this.getBaseMapper().incrementStatCount(postId, type) == 0,
                ErrorCode.POST_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decrementStatCount(Long postId, PostStatType type) {
        Preconditions.checkNotNull(postId, "帖子Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        Preconditions.checkArgument(type != PostStatType.VIEW, "不支持的类型");
        BusinessAsserts.check(
                this.getBaseMapper().decrementStatCount(postId, type) == 0,
                ErrorCode.POST_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMetaFlag(Long postId, PostMetaFlagType type, Boolean enabled) {
        Preconditions.checkNotNull(postId, "帖子Id不能为空");
        Preconditions.checkNotNull(type, "类型不能为空");
        Preconditions.checkNotNull(enabled, "状态不能为空");
        BusinessAsserts.check(
                this.getBaseMapper().updateMetaFlag(postId, type, enabled) == 0,
                ErrorCode.POST_NOT_EXIST);
    }
}




