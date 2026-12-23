package com.zeeyeh.quyvera.event;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 用户安全信息变更事件
 * @author Qinloren
 * @date 2026/12/22 13:11
 */
@Data
@AllArgsConstructor
public class UserSecurityChangedEvent {
    private Long userId;
}
