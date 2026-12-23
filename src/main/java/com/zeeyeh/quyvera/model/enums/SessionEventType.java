package com.zeeyeh.quyvera.model.enums;

/**
 * 会话事件类型
 * @author Qinloren
 * @date 2026/12/22 13:18
 */
public enum SessionEventType {
    CONNECTED,
    HEARTBEAT,
    FORCE_LOGOUT,
    SESSION_EXPIRED,
    PERMISSION_CHANGED,
    SERVICE_UNAVAILABLE
}
