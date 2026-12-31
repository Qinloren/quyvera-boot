package com.zeeyeh.quyvera.model.vo;

/**
 * 插件日志队列运行状态。
 * @author Qinloren
 * @date 2026/12/31 18:41
 */
public record PluginLogQueueStatusVo(
        int pendingCount,
        long droppedCount,
        long failedCount
) {
}