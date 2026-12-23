package com.zeeyeh.quyvera.listener;

import com.zeeyeh.quyvera.event.UserSecurityChangedEvent;
import com.zeeyeh.quyvera.service.LoginSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 用户安全信息变更事件监听器
 * @author Qinloren
 * @date 2026/12/22 13:12
 */
@Component
@RequiredArgsConstructor
public class UserSecurityChangedListener {

    private final LoginSessionService loginSessionService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(UserSecurityChangedEvent event) {
        loginSessionService.revokeAll(event.getUserId());
    }
}
