package com.zeeyeh.quyvera.config;

import cn.hutool.core.lang.Snowflake;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * id配置
 * @author Qinloren
 * @date 2026/12/21 15:36
 */
@Configuration
public class IdConfiguration {

    @Bean
    public Snowflake snowflake() {
        return new Snowflake();
    }
}
