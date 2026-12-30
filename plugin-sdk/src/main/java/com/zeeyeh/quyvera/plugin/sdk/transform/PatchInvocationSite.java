package com.zeeyeh.quyvera.plugin.sdk.transform;

/** 单次调用指令上下文；仅BEFORE_INVOKE/AFTER_INVOKE可用. */
public interface PatchInvocationSite {
    String getOwnerClassName();
    String getMethodName();
    String getDescriptor();
    /** 静态调用为null. */
    Object getReceiver();
    int getArgumentCount();
    Object getArgument(int index);
    /** 仅BEFORE_INVOKE允许修改调用实参. */
    void setArgument(int index, Object value);
    /** 仅AFTER_INVOKE可用；void为null. */
    Object getResult();
    /** 仅AFTER_INVOKE可用；void只能传null. */
    void setResult(Object value);
}
