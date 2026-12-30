package com.zeeyeh.quyvera.plugin.sdk.transform;

import com.zeeyeh.quyvera.plugin.sdk.api.PluginContext;

import java.util.Optional;

/**
 * 当前目标方法的上下文；仅在本次同步PatchHandler回调期间使用.
 * 参数是入口时捕获并经入口Patch修改后的快照，而不是方法执行中任意时刻的局部变量。
 */
public interface PatchInvocation {
    String getPluginId();
    PluginContext getPluginContext();
    TargetMethod getTargetMethod();
    /** 实例方法接收对象；静态方法为null. */
    Object getTarget();
    int getArgumentCount();
    Object getArgument(int index);
    /** 仅METHOD_ENTRY可修改参数；引用或基本类型包装类必须匹配声明类型. */
    void setArgument(int index, Object value);
    /** 仅METHOD_EXIT可用；void为null. */
    Object getReturnValue();
    /** 仅METHOD_EXIT可用；void只能传null. */
    void setReturnValue(Object value);
    Optional<PatchInvocationSite> getInvocationSite();
}
