package com.zeeyeh.quyvera.util.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import java.util.Map;

/**
 * 排序查询工具
 * @author Qinloren
 * @date 2026/12/28 13:47
 */
public final class SortQuery {

    private SortQuery() {
    }

    /**
     * 普通 Lambda 查询排序
     */
    public static <T> void applySort(
            LambdaQueryWrapper<T> query,
            String sort,
            String order,
            Map<String, SFunction<T, ?>> sortFields) {

        SFunction<T, ?> column = getSortColumn(sort, sortFields);

        if ("asc".equalsIgnoreCase(order)) {
            query.orderByAsc(column);
        } else if ("desc".equalsIgnoreCase(order)) {
            query.orderByDesc(column);
        } else {
            throw new IllegalArgumentException("不支持的排序方向");
        }
    }

    /**
     * MPJ 联表查询排序
     */
    public static <T> void applySort(
            MPJLambdaWrapper<T> query,
            String sort,
            String order,
            Map<String, SFunction<T, ?>> sortFields) {

        SFunction<T, ?> column = getSortColumn(sort, sortFields);

        if ("asc".equalsIgnoreCase(order)) {
            query.orderByAsc(column);
        } else if ("desc".equalsIgnoreCase(order)) {
            query.orderByDesc(column);
        } else {
            throw new IllegalArgumentException("不支持的排序方向");
        }
    }

    /**
     * 获取排序字段
     */
    private static <T> SFunction<T, ?> getSortColumn(
            String sort,
            Map<String, SFunction<T, ?>> sortFields) {

        SFunction<T, ?> column = sortFields.get(sort);

        if (column == null) {
            throw new IllegalArgumentException("不支持的排序字段");
        }

        return column;
    }
}