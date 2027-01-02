package com.zeeyeh.quyvera.service.impl;

import com.zeeyeh.quyvera.model.domain.*;
import com.zeeyeh.quyvera.model.enums.CommentStatus;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import com.zeeyeh.quyvera.model.enums.ReportStatus;
import com.zeeyeh.quyvera.model.vo.DashboardDistributionVo;
import com.zeeyeh.quyvera.model.vo.DashboardOverviewVo;
import com.zeeyeh.quyvera.model.vo.DashboardTrendVo;
import com.zeeyeh.quyvera.model.vo.DashboardVo;
import com.zeeyeh.quyvera.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 后台工作台 Service 实现
 * @author Qinloren
 * @date 2027/1/2 19:51
 */
@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserService userService;
    private final PostService postService;
    private final CommentService commentService;
    private final ReportService reportService;
    private final PlateService plateService;

    public AdminDashboardServiceImpl(UserService userService, PostService postService, CommentService commentService, ReportService reportService, PlateService plateService) {
        this.userService = userService;
        this.postService = postService;
        this.commentService = commentService;
        this.reportService = reportService;
        this.plateService = plateService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardVo getDashboardData() {
        ZoneId zoneId = ZoneId.systemDefault();
        OffsetDateTime now = OffsetDateTime.now(zoneId);
        // 最近7天与前7天
        OffsetDateTime currentStart = now.minusDays(7);
        OffsetDateTime previousStart = now.minusDays(14);
        // 统计概览
        DashboardOverviewVo overview = buildOverview(currentStart, previousStart, now);
        // 每日趋势
        List<DashboardTrendVo> trends = buildTrends(zoneId);
        // 最近30日板块分布
        List<DashboardDistributionVo> distributions = buildDistribution(now.minusDays(30), now);
        return new DashboardVo(overview, trends, distributions);
    }

    /**
     * 构建统计概览
     */
    private DashboardOverviewVo buildOverview(OffsetDateTime currentStart, OffsetDateTime previousStart, OffsetDateTime now) {
        // 用户统计
        long totalUsers = userService.lambdaQuery()
                .count();
        long currentUsers = userService.lambdaQuery()
                .ge(User::getCreateTime, currentStart)
                .lt(User::getCreateTime, now)
                .count();
        long previousUsers = userService.lambdaQuery()
                .ge(User::getCreateTime, previousStart)
                .lt(User::getCreateTime, currentStart)
                .count();
        // 帖子统计
        long totalPosts = postService.lambdaQuery()
                .count();
        long currentPosts = postService.lambdaQuery()
                .eq(Post::getStatus, PostStatus.PUBLISHED)
                .ge(Post::getCreateTime, currentStart)
                .lt(Post::getCreateTime, now)
                .count();
        long previousPosts = postService.lambdaQuery()
                .eq(Post::getStatus, PostStatus.PUBLISHED)
                .ge(Post::getCreateTime, previousStart)
                .lt(Post::getCreateTime, currentStart)
                .count();
        // 评论统计
        long totalComments = commentService.lambdaQuery()
                .eq(Comment::getDeleted, false)
                .count();
        long currentComments = commentService.lambdaQuery()
                .eq(Comment::getDeleted, false)
                .eq(Comment::getStatus, CommentStatus.PUBLISHED)
                .ge(Comment::getCreateTime, currentStart)
                .lt(Comment::getCreateTime, now)
                .count();
        long previousComments = commentService.lambdaQuery()
                .eq(Comment::getDeleted, false)
                .eq(Comment::getStatus, CommentStatus.PUBLISHED)
                .ge(Comment::getCreateTime, previousStart)
                .lt(Comment::getCreateTime, currentStart)
                .count();
        // 举报统计
        long pendingReports = reportService.lambdaQuery()
                .eq(Report::getStatus, ReportStatus.PENDING)
                .count();
        long currentReports = reportService.lambdaQuery()
                .ge(Report::getCreateTime, currentStart)
                .lt(Report::getCreateTime, now)
                .count();
        long previousReports = reportService.lambdaQuery()
                .ge(Report::getCreateTime, previousStart)
                .lt(Report::getCreateTime, currentStart)
                .count();
        return new DashboardOverviewVo(totalUsers, calculateGrowthRate(currentUsers, previousUsers), totalPosts, calculateGrowthRate(currentPosts, previousPosts), totalComments, calculateGrowthRate(currentComments, previousComments), pendingReports, calculateGrowthRate(currentReports, previousReports));
    }

    /**
     * 计算增长率
     */
    private BigDecimal calculateGrowthRate(long current, long previous) {
        if (previous == 0) {
            return current == 0 ? BigDecimal.ZERO : null;
        }
        return BigDecimal.valueOf(current - previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(previous), 1, RoundingMode.HALF_UP);
    }

    /**
     * 构建每日趋势
     */
    private List<DashboardTrendVo> buildTrends(ZoneId zoneId) {
        LocalDate endDate = LocalDate.now(zoneId);
        LocalDate startDate = endDate.minusDays(6);
        OffsetDateTime startTime = startDate.atStartOfDay(zoneId).toOffsetDateTime();
        OffsetDateTime endTime = endDate.plusDays(1).atStartOfDay(zoneId).toOffsetDateTime();
        // 查询最近7天的用户注册时间
        List<User> users = userService.lambdaQuery()
                .select(User::getCreateTime)
                .ge(User::getCreateTime, startTime)
                .lt(User::getCreateTime, endTime)
                .list();
        // 查询最近7天的已发布帖子
        List<Post> posts = postService.lambdaQuery()
                .select(Post::getCreateTime)
                .eq(Post::getStatus, PostStatus.PUBLISHED)
                .ge(Post::getCreateTime, startTime)
                .lt(Post::getCreateTime, endTime)
                .list();
        Map<LocalDate, Long> userDaily = countByDate(users, User::getCreateTime, zoneId);
        Map<LocalDate, Long> postDaily = countByDate(posts, Post::getCreateTime, zoneId);
        List<DashboardTrendVo> result = new ArrayList<>();
        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {
            result.add(new DashboardTrendVo(date, userDaily.getOrDefault(date, 0L), postDaily.getOrDefault(date, 0L)));
        }
        return result;
    }

    /**
     * 按日期统计记录数量
     */
    private <T> Map<LocalDate, Long> countByDate(List<T> records, Function<T, OffsetDateTime> timeGetter, ZoneId zoneId) {
        Map<LocalDate, Long> result = new HashMap<>();
        for (T record : records) {
            OffsetDateTime time = timeGetter.apply(record);
            if (time == null) {
                continue;
            }
            LocalDate date = time.atZoneSameInstant(zoneId).toLocalDate();
            result.merge(date, 1L, Long::sum);
        }
        return result;
    }

    /**
     * 构建板块内容分布
     */
    private List<DashboardDistributionVo> buildDistribution(OffsetDateTime startTime, OffsetDateTime endTime) {
        // 查询最近30天已发布帖子，只获取板块ID
        List<Post> posts = postService.lambdaQuery()
                .select(Post::getPlateId)
                .eq(Post::getStatus, PostStatus.PUBLISHED)
                .ge(Post::getCreateTime, startTime)
                .lt(Post::getCreateTime, endTime)
                .list();
        if (posts.isEmpty()) {
            return List.of();
        }
        // 按板块ID统计帖子数量
        Map<Long, Long> plateCounts = new HashMap<>();
        for (Post post : posts) {
            plateCounts.merge(post.getPlateId(), 1L, Long::sum);
        }
        // 获取有效板块ID
        List<Long> plateIds = plateCounts.keySet()
                .stream()
                .filter(Objects::nonNull)
                .toList();
        // 查询板块名称
        Map<Long, String> plateNames = plateIds.isEmpty()
                ? Map.of()
                : plateService.lambdaQuery()
                .select(Plate::getId, Plate::getName)
                .in(Plate::getId, plateIds)
                .list()
                .stream()
                .collect(Collectors.toMap(Plate::getId, Plate::getName));
        // 按板块名称汇总
        Map<String, Long> nameCounts = new HashMap<>();
        for (Map.Entry<Long, Long> entry : plateCounts.entrySet()) {
            String name = entry.getKey() == null ? "未归属板块" : plateNames.getOrDefault(entry.getKey(), "未归属板块");
            nameCounts.merge(name, entry.getValue(), Long::sum);
        }
        // 按帖子数量降序排列
        List<Map.Entry<String, Long>> sorted = nameCounts
                .entrySet()
                .stream()
                .sorted(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue).reversed())
                .toList();
        // 最多显示6项，剩余合并为其他
        List<Map.Entry<String, Long>> display = new ArrayList<>();
        if (sorted.size() > 6) {
            display.addAll(sorted.subList(0, 5));
            long otherCount = sorted.subList(5, sorted.size())
                    .stream()
                    .mapToLong(Map.Entry::getValue)
                    .sum();
            display.add(Map.entry("其他", otherCount));
        } else {
            display.addAll(sorted);
        }
        long total = nameCounts.values().stream().mapToLong(Long::longValue).sum();
        List<DashboardDistributionVo> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : display) {
            BigDecimal percentage = BigDecimal.valueOf(entry.getValue())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);
            result.add(new DashboardDistributionVo(entry.getKey(), percentage));
        }
        return result;
    }
}