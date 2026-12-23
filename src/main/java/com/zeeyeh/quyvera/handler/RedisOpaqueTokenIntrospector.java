package com.zeeyeh.quyvera.handler;

import com.zeeyeh.quyvera.model.domain.LoginSession;
import com.zeeyeh.quyvera.service.LoginSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RedisOpaqueTokenIntrospector
        implements OpaqueTokenIntrospector {

    private final LoginSessionService loginSessionService;

    @Override
    public OAuth2AuthenticatedPrincipal introspect(String token) {
        LoginSession session;

        try {
            session = loginSessionService.findByToken(token);

            if (session == null
                    || !loginSessionService.isValid(session)) {
                throw new BadOpaqueTokenException(
                        "登录会话无效或已过期"
                );
            }
        } catch (DataAccessException e) {
            throw new OAuth2IntrospectionException(
                    "认证服务暂时不可用",
                    e
            );
        }

        Map<String, Object> attributes = Map.of(
                "sub", session.userId().toString(),
                "username", session.username(),
                "sessionId", session.sessionId()
        );

        List<GrantedAuthority> authorities =
                session.authorities()
                        .stream()
                        .<GrantedAuthority>map(
                                SimpleGrantedAuthority::new
                        )
                        .toList();

        return new DefaultOAuth2AuthenticatedPrincipal(
                attributes,
                authorities
        );
    }
}