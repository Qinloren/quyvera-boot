package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.annotations.SkipResultDecorate;
import com.zeeyeh.quyvera.annotations.SkipResultWrapper;
import com.zeeyeh.quyvera.service.SseSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Sse接口控制器
 * @author Qinloren
 * @date 2026/12/22 13:38
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@SkipResultWrapper
@SkipResultDecorate
public class SseController {

    private final SseSessionService sseSessionService;

    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {
        String sessionId = principal.getAttribute("sessionId");
        return sseSessionService.subscribe(sessionId);
    }
}
