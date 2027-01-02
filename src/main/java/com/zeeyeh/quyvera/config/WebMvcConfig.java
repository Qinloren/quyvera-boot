package com.zeeyeh.quyvera.config;

import com.zeeyeh.quyvera.convert.BaseEnumConverterFactory;

import com.zeeyeh.quyvera.convert.OffsetDateTimeConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * Spring MVC配置类。
 * @author Qinloren
 * @date 2026/12/31 19:02
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new BaseEnumConverterFactory());
        registry.addConverter(new OffsetDateTimeConverter());
    }
}