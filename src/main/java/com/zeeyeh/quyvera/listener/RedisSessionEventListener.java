package com.zeeyeh.quyvera.listener;

import com.zeeyeh.quyvera.event.SessionEvent;
import com.zeeyeh.quyvera.model.enums.SessionEventType;
import com.zeeyeh.quyvera.service.SseSessionService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Redis 会话事件监听器
 * @author Qinloren
 * @date 2026/12/22 13:35
 */
@Component
@RequiredArgsConstructor
public class RedisSessionEventListener implements MessageListener {
    private final SseSessionService sseSessionService;

    @Override
    public void onMessage(Message message, byte @Nullable [] pattern) {
        String sessionId = new String(message.getBody(), StandardCharsets.UTF_8);
        sseSessionService.disconnect(sessionId, SessionEvent.of(SessionEventType.FORCE_LOGOUT, "登录会话已被撤销"));
    }
}
