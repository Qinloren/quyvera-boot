package com.zeeyeh.quyvera.event;

import com.zeeyeh.quyvera.model.enums.SessionEventType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

/**
 * 会话事件
 * @author Qinloren
 * @date 2026/12/22 13:18
 */
@Data
@AllArgsConstructor
public class SessionEvent {
    private SessionEventType type;
    private String message;
    private Instant timestamp;;
    public static SessionEvent of(SessionEventType type, String message) {
        return new SessionEvent(type, message, Instant.now());
    }
}
