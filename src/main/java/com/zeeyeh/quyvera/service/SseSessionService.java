package com.zeeyeh.quyvera.service;

import com.zeeyeh.quyvera.event.SessionEvent;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Sse会话 Service服务接口
 * @author Qinloren
 * @date 2026/12/22 13:20
 */
public interface SseSessionService {

    /**
     * 订阅
     * @param sessionId 会话Id
     * @return SseEmitter
     */
    SseEmitter subscribe(String sessionId);

    /**
     * 发送消息
     * @param sessionId 会话Id
     * @param event 会话事件
     */
    void send(String sessionId, SessionEvent event);

    /**
     * 断开连接
     * @param sessionId 会话Id
     * @param event 会话事件
     */
    void disconnect(String sessionId, SessionEvent event);

    /**
     * 心跳检测
     */
    void heartbeat();
}
