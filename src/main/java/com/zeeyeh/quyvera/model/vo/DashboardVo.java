package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 工作台完整数据
 * @author Qinloren
 * @date 2027/1/2 19:48
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardVo {

    /** 统计概览 */
    private DashboardOverviewVo overview;

    /** 每日趋势 */
    private List<DashboardTrendVo> trends;

    /** 内容分布 */
    private List<DashboardDistributionVo> contentDistribution;
}