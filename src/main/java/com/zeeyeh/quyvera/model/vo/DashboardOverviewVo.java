package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 工作台统计概览
 * @author Qinloren
 * @date 2027/1/2 19:47
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewVo {

    /** 用户总数 */
    private Long totalUsers;

    /** 用户增长率 */
    private BigDecimal userGrowthRate;

    /** 帖子总数 */
    private Long totalPosts;

    /** 帖子增长率 */
    private BigDecimal postGrowthRate;

    /** 评论总数 */
    private Long totalComments;

    /** 评论增长率 */
    private BigDecimal commentGrowthRate;

    /** 待处理举报数 */
    private Long pendingReports;

    /** 新增举报量增长率 */
    private BigDecimal reportGrowthRate;
}