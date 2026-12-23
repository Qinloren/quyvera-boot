package com.zeeyeh.quyvera.config;

import com.zeeyeh.quyvera.listener.RedisSessionEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * Redis监听配置
 * @author Qinloren
 * @date 2026/12/22 13:36
 */
@Slf4j
@Configuration(proxyBeanMethods = false)
public class RedisListenerConfig {

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(LettuceConnectionFactory redisConnectionFactory, RedisSessionEventListener redisSessionEventListener) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(redisConnectionFactory);
        container.addMessageListener(redisSessionEventListener, new ChannelTopic("auth:session:events"));
        return container;
    }

    @Bean
    public ApplicationRunner redisConnectionCheck(RedisConnectionFactory connectionFactory) {
        return args -> {
            try (RedisConnection connection = connectionFactory.getConnection()) {
                if (!"PONG".equals(connection.ping())) {
                    throw new IllegalStateException("Redis PING 响应异常");
                }
                log.info("Redis 连接检查成功");
            } catch (Exception e) {
                throw new IllegalStateException("Redis 连接失败，认证服务无法启动", e);
            }
        };
    }
}
