package com.zeeyeh.quyvera.handler;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * OffsetDateTime 时间戳反序列化器
 * @author Qinloren
 * @date 2027/1/2 23:37
 */
public class OffsetDateTimeTimestampDeserializer
        extends ValueDeserializer<OffsetDateTime> {

    @Override
    public OffsetDateTime deserialize(
            JsonParser parser,
            DeserializationContext context
    ) {
        // 数字类型的毫秒时间戳
        if (parser.currentToken() == JsonToken.VALUE_NUMBER_INT) {
            return Instant.ofEpochMilli(parser.getLongValue())
                    .atOffset(ZoneOffset.UTC);
        }

        // 兼容字符串时间戳和原有 ISO 时间格式
        if (parser.currentToken() == JsonToken.VALUE_STRING) {
            String value = parser.getString().trim();

            if (value.matches("-?\\d+")) {
                return Instant.ofEpochMilli(Long.parseLong(value))
                        .atOffset(ZoneOffset.UTC);
            }

            return OffsetDateTime.parse(value);
        }

        return (OffsetDateTime) context.handleUnexpectedToken(
                OffsetDateTime.class,
                parser
        );
    }
}