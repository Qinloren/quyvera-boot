package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.google.common.base.Optional;
import com.google.common.base.Strings;
import com.zeeyeh.quyvera.convert.ReportConvert;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.ReportMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.dto.report.ReportAdminPageQueryDto;
import com.zeeyeh.quyvera.model.dto.report.ReportCreateDto;
import com.zeeyeh.quyvera.model.dto.report.ReportHandleDto;
import com.zeeyeh.quyvera.model.dto.report.ReportPageQueryDto;
import com.zeeyeh.quyvera.model.enums.ReportReasonType;
import com.zeeyeh.quyvera.model.enums.ReportStatus;
import com.zeeyeh.quyvera.model.enums.ReportTargetType;
import com.zeeyeh.quyvera.model.vo.ReportAdminVo;
import com.zeeyeh.quyvera.model.vo.ReportVo;
import com.zeeyeh.quyvera.service.CommentService;
import com.zeeyeh.quyvera.service.PostService;
import com.zeeyeh.quyvera.service.ReportService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 举报表 Service服务接口实现
* @author Qinloren
* @date 2026-12-28 18:08:14
*/
@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {
    private final PostService postService;
    private final CommentService commentService;
    private final UserService userService;

    /**
     * 排序字段映射
     */
    private static final Map<String, SFunction<Report, ?>> sortFields = Map.of(
            "sortOrder", Report::getId,
            "createTime", Report::getCreateTime,
            "updateTime", Report::getUpdateTime
    );
    private final ReportConvert reportConvert;

    public ReportServiceImpl(PostService postService, CommentService commentService, UserService userService, ReportConvert reportConvert) {
        this.postService = postService;
        this.commentService = commentService;
        this.userService = userService;
        this.reportConvert = reportConvert;
    }


    /**
     * 提交举报
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReport(Long reporterId, ReportCreateDto dto) {
        // 检查举报者是否合法
        BusinessAsserts.check(reporterId == null || reporterId <= 0, ErrorCode.USER_NOT_EXIST);
        // 检查举报者是否存在
        BusinessAsserts.check(userService.getById(reporterId) == null, ErrorCode.USER_NOT_EXIST);
        // 检查举报目标是否存在
        validateTargetExists(dto.getTargetType(), dto.getTargetId());
        // 禁止用户举报自己
        BusinessAsserts.check(dto.getTargetType() == ReportTargetType.USER && reporterId.equals(dto.getTargetId()), ErrorCode.REPORT_CANNOT_REPORT_SELF);
        // OTHER 原因必须填写补充说明
        BusinessAsserts.check(dto.getReasonType() == ReportReasonType.OTHER && Strings.isNullOrEmpty(Strings.nullToEmpty(dto.getDescription()).trim()), ErrorCode.REPORT_OTHER_REASON_REQUIRED);
        // 检查是否存在相同的待处理举报
        BusinessAsserts.check(this.lambdaQuery().eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetType, dto.getTargetType())
                .eq(Report::getTargetId, dto.getTargetId())
                .eq(Report::getStatus, ReportStatus.PENDING)
                .count() > 0, ErrorCode.REPORT_DUPLICATE_PENDING);
        // 构建举报记录
        OffsetDateTime now = OffsetDateTime.now();
        Report report = reportConvert.toEntity(dto);
        report.setId(IdUtil.getSnowflakeNextId());
        report.setReporterId(reporterId);
        report.setStatus(ReportStatus.PENDING);
        report.setCreateTime(now);
        report.setUpdateTime(now);

        try {
            BusinessAsserts.check(!save(report), ErrorCode.REPORT_CREATE_FAILED);
        } catch (DuplicateKeyException e) {
            // 数据库唯一索引负责并发重复举报兜底
            throw new BusinessException(ErrorCode.REPORT_DUPLICATE_PENDING);
        }
    }

    /**
     * 分页查询自己的举报记录
     */
    @Override
    public PageResult<ReportVo> pageMyReports(Long reporterId, ReportPageQueryDto dto) {
        BusinessAsserts.check(reporterId == null || reporterId <= 0, ErrorCode.USER_NOT_EXIST);
        Page<Report> page = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Report> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Report::getReporterId, reporterId)
                // 举报目标类型
                .eq(dto.getTargetType() != null, Report::getTargetType, dto.getTargetType())
                // 举报原因类型
                .eq(dto.getReasonType() != null, Report::getReasonType, dto.getReasonType())
                // 举报处理状态
                .eq(dto.getStatus() != null, Report::getStatus, dto.getStatus());
        // 举报时间范围
        TimeRangeQuery.applyTimeRange(queryWrapper, Report::getCreateTime, dto.getCreateTime());
        // 排序
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        Page<Report> resultPage = this.page(page, queryWrapper);
        List<ReportVo> records = reportConvert.toVoList(resultPage.getRecords());
        return buildPageResult(resultPage, records);
    }

    /**
     * 查询自己的举报详情
     */
    @Override
    public ReportVo getMyReport(Long reporterId, Long reportId) {
        Report report = this.lambdaQuery()
                .eq(Report::getId, reportId)
                .eq(Report::getReporterId, reporterId)
                .one();
        BusinessAsserts.check(report == null, ErrorCode.REPORT_NOT_EXIST);
        return reportConvert.toVo(report);
    }


    /**
     * 管理员分页查询举报记录
     */
    @Override
    public PageResult<ReportAdminVo> pageAdminReports(ReportAdminPageQueryDto dto) {
        Page<Report> page = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Report> queryWrapper = new LambdaQueryWrapper<>();
        // 举报者ID
        queryWrapper.eq(dto.getReporterId() != null, Report::getReporterId, dto.getReporterId())
                // 举报目标类型
                .eq(dto.getTargetType() != null, Report::getTargetType, dto.getTargetType())
                // 举报目标ID
                .eq(dto.getTargetId() != null, Report::getTargetId, dto.getTargetId())
                // 举报原因类型
                .eq(dto.getReasonType() != null, Report::getReasonType, dto.getReasonType())
                // 举报处理状态
                .eq(dto.getStatus() != null, Report::getStatus, dto.getStatus())
                // 审核管理员ID
                .eq(dto.getHandlerId() != null, Report::getHandlerId, dto.getHandlerId());
        // 举报时间范围
        TimeRangeQuery.applyTimeRange(queryWrapper, Report::getCreateTime, dto.getCreateTime());
        // 审核时间范围
        TimeRangeQuery.applyTimeRange(queryWrapper, Report::getHandledTime, dto.getHandledTime());
        // 排序
        SortQuery.applySort(queryWrapper, dto.getSort(), dto.getOrder(), sortFields);
        Page<Report> resultPage = this.page(page, queryWrapper);
        queryWrapper.orderByDesc(Report::getId);
        List<ReportAdminVo> records = convertToReportAdminVoList(resultPage.getRecords());
        return buildPageResult(resultPage, records);
    }


    /**
     * 管理员查询举报详情
     */
    @Override
    public ReportAdminVo getAdminReportDetail(Long reportId) {
        Report report = this.getById(reportId);
        BusinessAsserts.check(report == null, ErrorCode.REPORT_NOT_EXIST);
        return convertToReportAdminVoList(Collections.singletonList(report)).getFirst();
    }


    /**
     * 管理员处理举报
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleReport(Long handlerId, Long reportId, ReportHandleDto dto) {
        // 校验审核结果
        BusinessAsserts.check(dto.getStatus() != ReportStatus.ACCEPTED && dto.getStatus() != ReportStatus.REJECTED, ErrorCode.REPORT_INVALID_HANDLE_STATUS);
        // 检查举报记录是否存在
        Report report = getById(reportId);
        BusinessAsserts.check(report == null, ErrorCode.REPORT_NOT_EXIST);
        // 检查举报是否已经处理
        BusinessAsserts.check(report.getStatus() != ReportStatus.PENDING, ErrorCode.REPORT_ALREADY_HANDLED);
        OffsetDateTime now = OffsetDateTime.now();
        // 执行条件更新
        BusinessAsserts.check(!this.lambdaUpdate()
                .eq(Report::getId, reportId)
                .eq(Report::getStatus, ReportStatus.PENDING)
                .set(Report::getStatus, dto.getStatus())
                .set(Report::getHandlerId, handlerId)
                .set(Report::getHandleRemark, dto.getHandleRemark())
                .set(Report::getHandledTime, now)
                .set(Report::getUpdateTime, now)
                .update(), ErrorCode.REPORT_HANDLE_CONFLICT);
    }

    /**
     * 检查举报目标是否存在
     */
    private void validateTargetExists(ReportTargetType targetType, Long targetId) {
        BusinessAsserts.check(targetType == null || targetId == null || targetId <= 0, ErrorCode.REPORT_INVALID_TARGET);
        boolean exists = switch (targetType) {
            case POST -> postService.getById(targetId) != null;
            case COMMENT -> commentService.getById(targetId) != null;
            case USER -> userService.getById(targetId) != null;
        };
        BusinessAsserts.check(!exists, ErrorCode.REPORT_INVALID_TARGET);
    }

    /**
     * 批量转换管理员端VO
     */
    private List<ReportAdminVo> convertToReportAdminVoList(List<Report> reports) {
        if (reports.isEmpty()) {
            return List.of();
        }
        // 收集需要查询的用户ID（举报者、审核管理员、被举报用户）
        Set<Long> userIds = reports.stream()
                .flatMap(report -> Stream.of(
                        report.getReporterId(),
                        report.getHandlerId(),
                        report.getTargetType() == ReportTargetType.USER ? report.getTargetId() : null
                ))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        // 收集需要查询的帖子ID
        Set<Long> postIds = reports.stream()
                .filter(report -> report.getTargetType() == ReportTargetType.POST)
                .map(Report::getTargetId)
                .collect(Collectors.toSet());
        // 收集需要查询的评论ID
        Set<Long> commentIds = reports.stream()
                .filter(report -> report.getTargetType() == ReportTargetType.COMMENT)
                .map(Report::getTargetId)
                .collect(Collectors.toSet());
        // 批量查询用户
        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        // 批量查询帖子
        Map<Long, Post> postMap = postIds.isEmpty() ? Map.of()
                : postService.listByIds(postIds).stream()
                .collect(Collectors.toMap(Post::getId, post -> post));
        // 批量查询评论
        Map<Long, Comment> commentMap = commentIds.isEmpty() ? Map.of()
                : commentService.listByIds(commentIds).stream()
                .collect(Collectors.toMap(Comment::getId, comment -> comment));
        // 转换举报记录
        List<ReportAdminVo> records = reportConvert.toAdminVoList(reports);
        // 填充额外信息
        for (int i = 0; i < reports.size(); i++) {
            Report report = reports.get(i);
            ReportAdminVo vo = records.get(i);
            // 举报者信息
            vo.setReporterUsername(
                    Optional.fromNullable(userMap.get(report.getReporterId()))
                            .transform(User::getUsername)
                            .orNull()
            );
            // 被举报对象摘要
            vo.setTargetSummary(resolveTargetSummary(report, userMap, postMap, commentMap));
            // 审核管理员信息
            vo.setHandlerUsername(
                    Optional.fromNullable(userMap.get(report.getHandlerId()))
                            .transform(User::getUsername)
                            .orNull()
            );
        }
        return records;
    }

    /**
     * 获取被举报对象摘要
     */
    private String resolveTargetSummary(Report report, Map<Long, User> userMap, Map<Long, Post> postMap, Map<Long, Comment> commentMap) {
        return switch (report.getTargetType()) {
            case POST -> Optional.fromNullable(postMap.get(report.getTargetId()))
                    .transform(Post::getTitle)
                    .or("帖子已不存在");
            case COMMENT -> Optional.fromNullable(commentMap.get(report.getTargetId()))
                    .transform(Comment::getContent)
                    .transform(this::abbreviate)
                    .or("评论已不存在");
            case USER -> Optional.fromNullable(userMap.get(report.getTargetId()))
                    .transform(User::getUsername)
                    .or("用户已不存在");
        };
    }


    /**
     * 截取摘要
     */
    private String abbreviate(String content) {
        String value = Strings.nullToEmpty(content);
        return value.length() <= 100 ? value : value.substring(0, 100) + "...";
    }


    /**
     * 构建分页响应
     */
    private <T, R> PageResult<R> buildPageResult(Page<T> page, List<R> records) {
        long current = page.getCurrent();
        long pages = page.getPages();
        return new PageResult<>(
                records,
                current,
                page.getSize(),
                page.getTotal(),
                pages,
                current <= 1,
                current >= pages,
                page.hasPrevious(),
                page.hasNext()
        );
    }
}




