package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.google.common.base.Preconditions;
import com.zeeyeh.quyvera.convert.PlateConvert;
import com.zeeyeh.quyvera.mapper.PlateMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Plate;
import com.zeeyeh.quyvera.model.domain.ref.PlateRef;
import com.zeeyeh.quyvera.model.dto.plate.PlateCreateDto;
import com.zeeyeh.quyvera.model.dto.plate.PlatePageQueryDto;
import com.zeeyeh.quyvera.model.dto.plate.PlateUpdateDto;
import com.zeeyeh.quyvera.model.enums.PlateStatType;
import com.zeeyeh.quyvera.model.vo.PlateRelationVo;
import com.zeeyeh.quyvera.model.vo.PlateVo;
import com.zeeyeh.quyvera.service.PlateService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.PlateRefQuery;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 板块表 Service 服务接口
 * @author Qinloren
 * @date  2026-12-23 22:12:01
 */
@Service
public class PlateServiceImpl extends ServiceImpl<PlateMapper, Plate> implements PlateService {

    private final PlateConvert plateConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Plate, ?>> sortFields = Map.of(
            "sortOrder", Plate::getSortOrder,
            "postCount", Plate::getPostCount,
            "todayPostCount", Plate::getTodayPostCount,
            "viewCount", Plate::getViewCount,
            "lastPostTime", Plate::getLastPostTime,
            "createTime", Plate::getCreateTime
    );

    public PlateServiceImpl(PlateConvert plateConvert, Snowflake snowflake) {
        this.plateConvert = plateConvert;
        this.snowflake = snowflake;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlateVo createPlate(PlateCreateDto dto) {
        BusinessAsserts.check(this.existsBySlug(dto.getSlug()), ErrorCode.PLATE_SLUG_ALREADY_EXIST);
        Plate plate = plateConvert.toEntity(dto);
        plate.setId(snowflake.nextId());
        plate.setCreateTime(OffsetDateTime.now());
        plate.setUpdateTime(OffsetDateTime.now());
        BusinessAsserts.check(!this.save(plate), ErrorCode.PLATE_CREATE_FAILED);
        return plateConvert.toVo(plate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlateVo updatePlate(Long plateId, PlateUpdateDto dto) {
        Plate plate = this.getById(plateId);
        BusinessAsserts.check(plate == null, ErrorCode.PLATE_NOT_EXIST);
        boolean isUpdateParentId = dto.getParentId() != null && !Objects.equals(dto.getParentId(), plate.getParentId());
        boolean isUpdateName = StrUtil.isNotBlank(dto.getName()) && !Objects.equals(dto.getName(), plate.getName());
        boolean isUpdateDescription = StrUtil.isNotBlank(dto.getDescription()) && !Objects.equals(dto.getDescription(), plate.getDescription());
        boolean isUpdateSlug = StrUtil.isNotBlank(dto.getSlug()) && !Objects.equals(dto.getSlug(), plate.getSlug());
        boolean isUpdateIcon = StrUtil.isNotBlank(dto.getIcon()) && !Objects.equals(dto.getIcon(), plate.getIcon());
        boolean isUpdateOrder = dto.getOrder() != null && !Objects.equals(dto.getOrder(), plate.getSortOrder());
        boolean isUpdateStatus = dto.getStatus() != null && !Objects.equals(dto.getStatus(), plate.getStatus());
        if (!isUpdateParentId && !isUpdateName && !isUpdateDescription && !isUpdateSlug && !isUpdateIcon && !isUpdateOrder && !isUpdateStatus) {
            return plateConvert.toVo(plate);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdateParentId, Plate::getParentId, dto.getParentId())
                .set(isUpdateName, Plate::getName, dto.getName())
                .set(isUpdateDescription, Plate::getDescription, dto.getDescription())
                .set(isUpdateSlug, Plate::getSlug, dto.getSlug())
                .set(isUpdateIcon, Plate::getIcon, dto.getIcon())
                .set(isUpdateOrder, Plate::getSortOrder, dto.getOrder())
                .set(isUpdateStatus, Plate::getStatus, dto.getStatus())
                .eq(Plate::getId, plateId)
                .update(), ErrorCode.PLATE_UPDATE_FAILED);
        plate = this.getById(plateId);
        return plateConvert.toVo(plate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlate(Long plateId) {
        Plate plate = this.getById(plateId);
        BusinessAsserts.check(plate == null, ErrorCode.PLATE_NOT_EXIST);
        BusinessAsserts.check(!this.removeById(plateId), ErrorCode.PLATE_DELETE_FAILED);
    }

    @Override
    public PageResult<PlateVo> pageQuery(PlatePageQueryDto dto) {
        Page<Plate> platePage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Plate> queryChainWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryChainWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryChainWrapper.eq(dto.getParentId() != null, Plate::getParentId, dto.getParentId())
                .like(StrUtil.isNotBlank(dto.getName()), Plate::getName, dto.getName())
                .eq(dto.getStatus() != null, Plate::getStatus, dto.getStatus());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, Plate::getCreateTime, dto.getCreateTime());
        TimeRangeQuery.applyTimeRange(queryChainWrapper, Plate::getUpdateTime, dto.getUpdateTime());
        Page<Plate> page = this.page(platePage, queryChainWrapper);
        List<PlateVo> list = plateConvert.toVoList(page.getRecords());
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
    @Transactional(readOnly = true)
    public PlateRelationVo getPlateRelations(Long plateId) {
        Plate plate = this.getById(plateId);
        BusinessAsserts.check(plate == null, ErrorCode.PLATE_NOT_EXIST);
        List<Plate> ancestors = this.getBaseMapper().selectAncestors(plateId);
        List<Plate> children = this.getBaseMapper().selectChildren(plateId);
        PlateVo plateVo = plateConvert.toVo(plate);
        List<PlateVo> ancestorsVos = plateConvert.toVoList(ancestors);
        List<PlateVo> childrenVos = plateConvert.toVoList(children);
        return new PlateRelationVo(plateVo, ancestorsVos, childrenVos);
    }

    @Override
    public PlateVo getPlate(PlateRef ref) {
        Long plateId = this.requirePlateId(ref);
        Plate plate = this.getById(plateId);
        BusinessAsserts.check(plate == null, ErrorCode.PLATE_NOT_EXIST);
        return plateConvert.toVo(plate);
    }

    @Override
    public Long requirePlateId(PlateRef ref) {
        if (ref instanceof  PlateRef.ByPlateId(Long plateId)) {
            return plateId;
        }
        Plate plate = this.getBaseMapper().selectOne(PlateRefQuery.build(ref).select(Plate::getIcon));
        return plate == null ? null : plate.getId();
    }

    @Override
    public boolean existsBySlug(String slug) {
        return StrUtil.isNotBlank(slug) && this.lambdaQuery()
                .eq(Plate::getSlug, slug).exists();
    }

    @Override
    public void updateLastPost(Long plateId, String postTitle, OffsetDateTime postTime) {
        Preconditions.checkNotNull(plateId, "板块Id不能为空");
        Plate plate = this.getById(plateId);
        BusinessAsserts.check(plate == null, ErrorCode.PLATE_NOT_EXIST);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Plate::getLastPostTitle, postTitle)
                .set(Plate::getLastPostTime, postTime)
                .eq(Plate::getId, plateId)
                .update(), ErrorCode.PLATE_LAST_POST_UPDATE_FAILED);
    }

    @Override
    public void incrementStatCount(Long plateId, PlateStatType type) {
        Preconditions.checkNotNull(plateId, "板块Id不能为空");
        Preconditions.checkNotNull(type, "统计类型不能为空");
        BusinessAsserts.check(this.getBaseMapper().incrementStatCount(plateId, type) == 0, ErrorCode.PLATE_NOT_EXIST);
    }

    @Override
    public void decrementStatCount(Long plateId, PlateStatType type) {
        Preconditions.checkNotNull(plateId, "板块Id不能为空");
        Preconditions.checkNotNull(type, "统计类型不能为空");
        BusinessAsserts.check(this.getBaseMapper().decrementStatCount(plateId, type) == 0, ErrorCode.PLATE_NOT_EXIST);
    }
}




