package com.zeeyeh.quyvera.service.impl;

import com.zeeyeh.quyvera.config.properties.AuthProperties;
import com.zeeyeh.quyvera.event.SessionEvent;
import com.zeeyeh.quyvera.model.enums.SessionEventType;
import com.zeeyeh.quyvera.service.LoginSessionService;
import com.zeeyeh.quyvera.service.SseSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sse会话 Service服务接口实现
 * @author Qinloren
 * @date 2026/12/22 13:22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SseSessionServiceImpl implements SseSessionService {

    private final ConcurrentHashMap<String, Set<SseEmitter>> connections = new ConcurrentHashMap<>();
    private final AuthProperties authProperties;
    private final LoginSessionService loginSessionService;

    @Override
    public SseEmitter subscribe(String sessionId) {
        SseEmitter sseEmitter = new SseEmitter(authProperties.getSseTimeout().toMillis());
        sseEmitter.onCompletion(() -> remove(sessionId, sseEmitter));
        sseEmitter.onTimeout(() -> {
            remove(sessionId, sseEmitter);
            sseEmitter.complete();
        });
        sseEmitter.onError(error -> remove(sessionId, sseEmitter));
        connections.compute(sessionId, (key, sseEmitters) -> {
            if (sseEmitters == null) {
                sseEmitters = ConcurrentHashMap.newKeySet();
            }
            if (sseEmitters.size() >= authProperties.getMaxSseConnections()) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "SSE 连接数超过限制");
            }
            sseEmitters.add(sseEmitter);
            return sseEmitters;
        });
        try {
            if (!loginSessionService.isActive(sessionId)) {
                remove(sessionId, sseEmitter);
                sseEmitter.complete();
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录会话已失效");
            }
            sendToSseEmitter(sessionId, sseEmitter, SessionEvent.of(
                    SessionEventType.CONNECTED, "连接成功"
            ));
            return sseEmitter;
        } catch (RuntimeException e) {
            remove(sessionId, sseEmitter);
            sseEmitter.complete();
            throw e;
        }
    }

    @Override
    public void send(String sessionId, SessionEvent event) {
        Set<SseEmitter> sseEmitters = connections.get(sessionId);
        if (sseEmitters == null) {
            return;
        }
        for (SseEmitter sseEmitter : sseEmitters) {
            sendToSseEmitter(sessionId, sseEmitter, event);
        }
    }

    @Override
    public void disconnect(String sessionId, SessionEvent event) {
        Set<SseEmitter> sseEmitters = connections.remove(sessionId);
        if (sseEmitters == null) {
            return;
        }
        for (SseEmitter sseEmitter : sseEmitters) {
            sendToSseEmitter(sessionId, sseEmitter, event);
            sseEmitter.complete();
        }
    }

    @Override
    @Scheduled(fixedDelayString = "${quyvera.auth.heartbeat-interval:30s}")
    public void heartbeat() {
        for (String sessionId : connections.keySet()) {
            try {
                if (!loginSessionService.isActive(sessionId)) {
                    disconnect(sessionId, SessionEvent.of(SessionEventType.SESSION_EXPIRED, "登录会话已过期"));
                    continue;
                }
                send(sessionId, SessionEvent.of(SessionEventType.HEARTBEAT, "heartbeat"));
            } catch (Exception e) {
                log.error("SSE 会话检查失败", e);
                disconnect(sessionId, SessionEvent.of(SessionEventType.SERVICE_UNAVAILABLE, "认证服务暂时不可用"));
            }
        }
    }

    private void sendToSseEmitter(String sessionId, SseEmitter sseEmitter, SessionEvent event) {
        try {
            sseEmitter.send(SseEmitter.event()
                    .name(event.getType().name())
                    .data(event));
        } catch (Exception e) {
            remove(sessionId, sseEmitter);
            sseEmitter.completeWithError(e);
        }
    }

    private void remove(String sessionId, SseEmitter sseEmitter) {
        connections.computeIfPresent(sessionId, (key, sseEmitters) -> {
            sseEmitters.remove(sseEmitter);
            return sseEmitters.isEmpty() ? null : sseEmitters;
        });
    }
}
