package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * 插件转换处理器.
 * @author Qinloren
 * @date 2026/12/29 13:08
 */
@FunctionalInterface
public interface PatchHandler {
    /**
     * 执行插件自定义逻辑.
     * @param invocation 转换执行上下文
     * @return 处理结果
     */
    PatchDecision handle(PatchInvocation invocation) throws Exception;
}
