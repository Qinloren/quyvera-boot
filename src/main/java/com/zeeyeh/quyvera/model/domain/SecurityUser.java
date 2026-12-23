package com.zeeyeh.quyvera.model.domain;

import com.zeeyeh.quyvera.model.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * @author Qinloren
 * @date 2026/12/21 16:27
 */
@Getter
@AllArgsConstructor
public class SecurityUser implements UserDetails, CredentialsContainer {

    /**
     * 用户Id
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     *
     */
    private String password;

    /**
     * 状态
     */
    private UserStatus status;

    /**
     * 认证版本
     */
    private Long authVersion;

    /**
     * 权限
     */
    private final Collection<? extends GrantedAuthority> authorities;

    @Override
    public boolean isEnabled() {
        return status == UserStatus.NORMAL;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.BANNED;
    }

    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}
