package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.PostTypeConvert;
import com.zeeyeh.quyvera.handler.Fastjson2JsonbTypeHandler;
import com.zeeyeh.quyvera.mapper.PostTypeMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.PostType;
import com.zeeyeh.quyvera.model.domain.ref.PostTypeRef;
import com.zeeyeh.quyvera.model.dto.post.PostTypeCreateDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeEnabledPageQueryDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypePageQueryDto;
import com.zeeyeh.quyvera.model.dto.post.PostTypeUpdateDto;
import com.zeeyeh.quyvera.model.vo.PostTypeVo;
import com.zeeyeh.quyvera.service.PostTypeService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.PostTypeQuery;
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
 * 帖子类型表 service服务接口实现
 * @author Qinloren
 * @date  2026-12-26 12:30:19
 */
@Service
public class PostTypeServiceImpl extends ServiceImpl<PostTypeMapper, PostType> implements PostTypeService {

    private final PostTypeConvert postTypeConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<PostType, ?>> sortFields = Map.of(
            "sortOrder", PostType::getSortOrder,
            "createTime", PostType::getCreateTime,
            "updateTime", PostType::getUpdateTime
    );

    public PostTypeServiceImpl(PostTypeConvert postTypeConvert, Snowflake snowflake) {
        this.postTypeConvert = postTypeConvert;
        this.snowflake = snowflake;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostTypeVo createPostType(PostTypeCreateDto dto) {
        BusinessAsserts.check(this.existByCode(dto.getCode()), ErrorCode.POST_TYPE_CODE_ALREADY_EXIST);
        PostType postType = postTypeConvert.toEntity(dto);
        postType.setId(snowflake.nextId());
        postType.setCreateTime(OffsetDateTime.now());
        postType.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(postType), ErrorCode.POST_TYPE_CREATE_FAILED);
        return postTypeConvert.toVo(postType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostTypeVo updatePostType(Long postTypeId, PostTypeUpdateDto dto) {
        PostType postType = this.getById(postTypeId);
        BusinessAsserts.check(postType == null, ErrorCode.POST_TYPE_NOT_EXIST);
        boolean isUpdateCode = StrUtil.isNotBlank(dto.getCode()) && !Objects.equals(postType.getCode(), dto.getCode());
        boolean isUpdateName = StrUtil.isNotBlank(dto.getName()) && !Objects.equals(postType.getName(), dto.getName());
        boolean isUpdateDescription = StrUtil.isNotBlank(dto.getDescription()) && !Objects.equals(postType.getDescription(), dto.getDescription());
        boolean isUpdateTemplateKey = StrUtil.isNotBlank(dto.getTemplateKey()) && !Objects.equals(postType.getTemplateKey(), dto.getTemplateKey());
        boolean isUpdateConfig = dto.getConfig() != null && !Objects.equals(postType.getConfig(), dto.getConfig());
        boolean isUpdateSortOrder = dto.getSortOrder() != null && !Objects.equals(postType.getSortOrder(), dto.getSortOrder());
        boolean isUpdateEnabled = dto.getEnabled() != null && !Objects.equals(postType.getEnabled(), dto.getEnabled());
        if (isUpdateCode) {
            BusinessAsserts.check(this.lambdaQuery()
                    .eq(PostType::getCode, dto.getCode())
                    .exists(), ErrorCode.POST_TYPE_CODE_ALREADY_EXIST);
        }
        if (!isUpdateCode && !isUpdateName && !isUpdateDescription && !isUpdateTemplateKey && !isUpdateConfig && !isUpdateSortOrder && !isUpdateEnabled) {
            return postTypeConvert.toVo(postType);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdateCode, PostType::getCode, dto.getCode())
                .set(isUpdateName, PostType::getName, dto.getName())
                .set(isUpdateDescription, PostType::getDescription, dto.getDescription())
                .set(isUpdateTemplateKey, PostType::getTemplateKey, dto.getTemplateKey())
                .set(isUpdateConfig, PostType::getConfig, dto.getConfig(), Fastjson2JsonbTypeHandler.MAPPING)
                .set(isUpdateSortOrder, PostType::getSortOrder, dto.getSortOrder())
                .set(isUpdateEnabled, PostType::getEnabled, dto.getEnabled())
                .eq(PostType::getId, postTypeId)
                .update(), ErrorCode.POST_TYPE_UPDATE_FAILED);
        postType = this.getById(postTypeId);
        return postTypeConvert.toVo(postType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePostType(Long postTypeId) {
        PostType postType = this.getById(postTypeId);
        BusinessAsserts.check(postType == null, ErrorCode.POST_TYPE_NOT_EXIST);
        BusinessAsserts.check(!this.removeById(postTypeId), ErrorCode.POST_TYPE_DELETE_FAILED);
    }

    @Override
    public PostTypeVo getPostType(PostTypeRef ref) {
        Long postTypeId = this.requirePostTypeId(ref);
        PostType postType = this.getById(postTypeId);
        BusinessAsserts.check(postType == null, ErrorCode.POST_TYPE_NOT_EXIST);
        return postTypeConvert.toVo(postType);
    }

    @Override
    public Long requirePostTypeId(PostTypeRef ref) {
        if (ref instanceof PostTypeRef.ByPostTypeId(Long postTypeId)) {
            return postTypeId;
        }
        PostType postType = this.getBaseMapper().selectOne(
                PostTypeQuery.build(ref).select(PostType::getId)
        );
        return postType == null ? null : postType.getId();
    }

    @Override
    public PageResult<PostTypeVo> pageQuery(PostTypePageQueryDto dto) {
        Page<PostType> postTypePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<PostType> queryChainWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryChainWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryChainWrapper.eq(StrUtil.isNotBlank(dto.getCode()), PostType::getCode, dto.getCode())
                .like(StrUtil.isNotBlank(dto.getName()), PostType::getName, dto.getName())
                .like(StrUtil.isNotBlank(dto.getDescription()), PostType::getDescription, dto.getDescription())
                .eq(StrUtil.isNotBlank(dto.getTemplateKey()), PostType::getTemplateKey, dto.getTemplateKey())
                .like(dto.getConfig() != null, PostType::getConfig, dto.getConfig())
                .eq(dto.getEnabled() != null, PostType::getEnabled, dto.getEnabled());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, PostType::getCreateTime, dto.getCreateTime());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, PostType::getUpdateTime, dto.getUpdateTime());
        return buildPageResult(postTypePage, queryChainWrapper);
    }

    @Override
    public PageResult<PostTypeVo> pageQueryEnabled(PostTypeEnabledPageQueryDto dto) {
        Page<PostType> postTypePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<PostType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PostType::getEnabled, true);
        return buildPageResult(postTypePage, queryWrapper);
    }

    @NonNull
    private PageResult<PostTypeVo> buildPageResult(Page<PostType> postTypePage, LambdaQueryWrapper<PostType> queryWrapper) {
        Page<PostType> page = this.page(postTypePage, queryWrapper);
        List<PostTypeVo> list = postTypeConvert.toVoList(page.getRecords());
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
    public void enablePostType(Long postTypeId) {
        PostType postType = this.getById(postTypeId);
        BusinessAsserts.check(postType == null, ErrorCode.POST_TYPE_NOT_EXIST);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(PostType::getEnabled, true)
                .eq(PostType::getId, postTypeId)
                .update(), ErrorCode.POST_TYPE_ENABLE_FAILED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disablePostType(Long postTypeId) {
        PostType postType = this.getById(postTypeId);
        BusinessAsserts.check(postType == null, ErrorCode.POST_TYPE_NOT_EXIST);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(PostType::getEnabled, false)
                .eq(PostType::getId, postTypeId)
                .update(), ErrorCode.POST_TYPE_DISABLE_FAILED);
    }

    @Override
    public boolean existByCode(String code) {
        return StrUtil.isNotBlank(code) && this.lambdaQuery()
                .eq(PostType::getCode, code)
                .exists();
    }
}




