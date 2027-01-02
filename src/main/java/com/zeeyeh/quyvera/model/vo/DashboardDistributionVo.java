package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 板块内容分布
 * @author Qinloren
 * @date 2027/1/2 19:48
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDistributionVo {

    /** 板块名称 */
    private String name;

    /** 占比 */
    private BigDecimal value;
}