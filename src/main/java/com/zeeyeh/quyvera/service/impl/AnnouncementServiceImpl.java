package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.AnnouncementConvert;
import com.zeeyeh.quyvera.mapper.AnnouncementMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Announcement;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementCreateDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementPageQueryDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementUpdateDto;
import com.zeeyeh.quyvera.model.enums.AnnouncementStatus;
import com.zeeyeh.quyvera.model.vo.AnnouncementVo;
import com.zeeyeh.quyvera.service.AnnouncementNotificationAsyncService;
import com.zeeyeh.quyvera.service.AnnouncementService;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.SecurityUtil;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 公告表 Service服务接口实现
 * @author Qinloren
 * @date 2026-12-27 22:09:21
 */
@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    private final AnnouncementConvert announcementConvert;
    private final Snowflake snowflake;
    private final Map<String, SFunction<Announcement, ?>> sortFields = Map.of(
            "createTime", Announcement::getCreateTime,
            "publishedTime", Announcement::getPublishedTime
    );
    private final NotificationService notificationService;
    private final UserService userService;
    private final AnnouncementNotificationAsyncService announcementNotificationAsyncService;

    public AnnouncementServiceImpl(AnnouncementConvert announcementConvert, Snowflake snowflake, NotificationService notificationService, UserService userService, AnnouncementNotificationAsyncService announcementNotificationAsyncService) {
        this.announcementConvert = announcementConvert;
        this.snowflake = snowflake;
        this.notificationService = notificationService;
        this.userService = userService;
        this.announcementNotificationAsyncService = announcementNotificationAsyncService;
    }

    @Override
    public AnnouncementVo createAnnouncement(AnnouncementCreateDto dto) {
        Announcement announcement = announcementConvert.toEntity(dto);
        announcement.setId(snowflake.nextId());
        announcement.setStatus(AnnouncementStatus.DRAFT);
        announcement.setCreateTime(OffsetDateTime.now());
        announcement.setUpdateTime(OffsetDateTime.now());
        Long userId = SecurityUtil.getCurrentUserId();
        announcement.setUserId(userId);
        BusinessAsserts.check(!this.save(announcement), ErrorCode.ANNOUNCEMENT_CREATE_FAILED);
        return announcementConvert.toVo(announcement);
    }

    @Override
    public AnnouncementVo updateAnnouncement(Long announcementId, AnnouncementUpdateDto dto) {
        Announcement announcement = this.getById(announcementId);
        BusinessAsserts.check(announcement == null, ErrorCode.ANNOUNCEMENT_NOT_EXIST);
        BusinessAsserts.check(announcement.getStatus() == AnnouncementStatus.PUBLISHED, ErrorCode.ANNOUNCEMENT_CURRENT_STATUS_NOT_SUPPORT);
        boolean isUpdateTitle = StrUtil.isNotBlank(dto.getTitle()) && !Objects.equals(announcement.getTitle(), dto.getTitle());
        boolean isUpdateContent = StrUtil.isNotBlank(dto.getContent()) && !Objects.equals(announcement.getContent(), dto.getContent());
        if (!isUpdateTitle && !isUpdateContent) {
            return announcementConvert.toVo(announcement);
        }
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(isUpdateTitle, Announcement::getTitle, dto.getTitle())
                .set(isUpdateContent, Announcement::getContent, dto.getContent())
                .eq(Announcement::getId, announcementId)
                .update(), ErrorCode.ANNOUNCEMENT_UPDATE_FAILED);
        announcement = this.getById(announcementId);
        return announcementConvert.toVo(announcement);
    }

    @Override
    public void deleteAnnouncement(Long announcementId) {
        Announcement announcement = this.getById(announcementId);
        BusinessAsserts.check(announcement == null, ErrorCode.ANNOUNCEMENT_NOT_EXIST);
        BusinessAsserts.check(!this.removeById(announcementId), ErrorCode.ANNOUNCEMENT_DELETE_FAILED);
    }

    @Override
    public AnnouncementVo getAnnouncement(Long announcementId) {
        Announcement announcement = this.getById(announcementId);
        BusinessAsserts.check(announcement == null, ErrorCode.ANNOUNCEMENT_NOT_EXIST);
        return announcementConvert.toVo(announcement);
    }

    @Override
    public void withdrawnAnnouncement(Long announcementId) {
        Announcement announcement = this.getById(announcementId);
        BusinessAsserts.check(announcement == null, ErrorCode.ANNOUNCEMENT_NOT_EXIST);
        BusinessAsserts.check(announcement.getStatus() != AnnouncementStatus.PUBLISHED, ErrorCode.ANNOUNCEMENT_CURRENT_STATUS_NOT_SUPPORT);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Announcement::getStatus, AnnouncementStatus.WITHDRAWN)
                .eq(Announcement::getId, announcementId)
                .update(), ErrorCode.ANNOUNCEMENT_WITHDRAW_FAILED);
    }

    @Override
    public void setAnnouncementTop(Long announcementId, Boolean isTop) {
        Announcement announcement = this.getById(announcementId);
        BusinessAsserts.check(announcement == null, ErrorCode.ANNOUNCEMENT_NOT_EXIST);
        BusinessAsserts.check(announcement.getStatus() != AnnouncementStatus.PUBLISHED, ErrorCode.ANNOUNCEMENT_CURRENT_STATUS_NOT_SUPPORT);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Announcement::getIsTop, isTop)
                .eq(Announcement::getId, announcementId)
                .update(), ErrorCode.ANNOUNCEMENT_UPDATE_FAILED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishAnnouncement(Long announcementId) {
        Announcement announcement = this.getById(announcementId);
        BusinessAsserts.check(announcement == null, ErrorCode.ANNOUNCEMENT_NOT_EXIST);
        BusinessAsserts.check(announcement.getStatus() == AnnouncementStatus.PUBLISHED, ErrorCode.ANNOUNCEMENT_ALREADY_PUBLISHED);
        BusinessAsserts.check(!this.lambdaUpdate()
                .set(Announcement::getStatus, AnnouncementStatus.PUBLISHED)
                .set(Announcement::getPublishedTime, OffsetDateTime.now())
                .eq(Announcement::getId, announcementId)
                .eq(Announcement::getStatus, announcement.getStatus())
                .update(), ErrorCode.ANNOUNCEMENT_PUBLISH_FAILED);
        // 更新实体状态
        announcement = this.getById(announcementId);
        String title = announcement.getTitle();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                announcementNotificationAsyncService.sendNotification(announcementId, title);
            }
        });
    }

    @Override
    public PageResult<AnnouncementVo> pageQueryAnnouncement(AnnouncementPageQueryDto dto) {
        LambdaQueryWrapper<Announcement> query = buildAnnouncementQuery(dto, null);
        return buildPageResult(dto, query);
    }

    @Override
    public PageResult<AnnouncementVo> pageQueryPublishedAnnouncement(AnnouncementPageQueryDto dto) {
        LambdaQueryWrapper<Announcement> query = buildAnnouncementQuery(dto, AnnouncementStatus.PUBLISHED);
        return buildPageResult(dto, query);
    }


    /**
     * 构建公告查询条件
     *
     * @param dto 查询参数
     * @param status 指定公告状态，为 null 时不限制状态
     * @return 公告查询条件
     */
    private LambdaQueryWrapper<Announcement> buildAnnouncementQuery(AnnouncementPageQueryDto dto, AnnouncementStatus status) {
        LambdaQueryWrapper<Announcement> query = new LambdaQueryWrapper<>();
        query.like(StrUtil.isNotBlank(dto.getTitle()), Announcement::getTitle, dto.getTitle())
                .eq(status != null, Announcement::getStatus, status)
                .eq(status == null && dto.getStatus() != null, Announcement::getStatus, dto.getStatus())
                .eq(dto.getIsTop() != null, Announcement::getIsTop, dto.getIsTop())
                .eq(dto.getUserId() != null, Announcement::getUserId, dto.getUserId());
        TimeRangeQuery.applyTimeRange(query, Announcement::getCreateTime, dto.getCreateTime());
        TimeRangeQuery.applyTimeRange(query, Announcement::getPublishedTime, dto.getPublishTime());
        return query;
    }


    /**
     * 执行公告分页查询并转换结果
     *
     * @param dto 分页查询参数
     * @param query 公告查询条件
     * @return 公告分页结果
     */
    private PageResult<AnnouncementVo> buildPageResult(AnnouncementPageQueryDto dto, LambdaQueryWrapper<Announcement> query) {
        Page<Announcement> announcementPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        SortQuery.applySort(query, dto.getSort(), dto.getOrder(), sortFields);
        Page<Announcement> page = this.page(announcementPage, query);
        List<AnnouncementVo> list = announcementConvert.toVoList(page.getRecords());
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
    public List<AnnouncementVo> listLatestAnnouncement(Integer limit) {
        int size = limit == null ? 5 : Math.clamp(limit, 1, 20);
        List<Announcement> list = this.lambdaQuery()
                .eq(Announcement::getStatus, AnnouncementStatus.PUBLISHED)
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getPublishedTime)
                .last("limit " + size)
                .list();
        return announcementConvert.toVoList(list);
    }
}