package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 每日数据趋势
 * @author Qinloren
 * @date 2027/1/2 19:48
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardTrendVo {

    /** 日期 */
    private LocalDate date;

    /** 新增用户 */
    private Long newUsers;

    /** 新增帖子 */
    private Long newPosts;
}