package com.zeeyeh.quyvera.util.query;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.zeeyeh.quyvera.model.dto.TimeRangeDto;

/**
 * @author Qinloren
 * @date 2026/12/26 15:18
 */
public class TimeRangeQuery {
    private TimeRangeQuery() {
    }

    public static <T, R extends Comparable<? super R>> void applyTimeRange(
            LambdaQueryChainWrapper<T> wrapper,
            SFunction<T, R> column,
            TimeRangeDto timeRange
    ) {
        if (timeRange == null) {
            return;
        }
        wrapper.ge(timeRange.getStartTime() != null,
                        column,
                        timeRange.getStartTime())
                .le(timeRange.getEndTime() != null,
                        column,
                        timeRange.getEndTime());
    }
}
