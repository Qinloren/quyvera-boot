package com.zeeyeh.quyvera.service.impl;

import com.zeeyeh.quyvera.model.domain.SecurityUser;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import com.zeeyeh.quyvera.service.SecurityUserDetailsService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.query.UserRefQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/12/21 16:34
 */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsServiceImpl implements SecurityUserDetailsService {
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        UserRef ref;
        try {
            ref = UserRef.parse(identifier);
        } catch (IllegalArgumentException e) {
            throw new UsernameNotFoundException("用户不存在");
        }
        User user = userService.getOne(UserRefQuery.build(ref));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        return new SecurityUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getStatus(),
                user.getAuthVersion(),
                List.of()
        );
    }
}
