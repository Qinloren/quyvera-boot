package com.zeeyeh.quyvera.convert;

import org.springframework.core.convert.converter.Converter;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * HTTP 请求参数时间转换器
 * @author Qinloren
 * @date 2027/1/2 23:39
 */
public class OffsetDateTimeConverter
        implements Converter<String, OffsetDateTime> {

    @Override
    public OffsetDateTime convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        String value = source.trim();

        if (value.matches("-?\\d+")) {
            return Instant.ofEpochMilli(Long.parseLong(value))
                    .atOffset(ZoneOffset.UTC);
        }

        return OffsetDateTime.parse(value);
    }
}