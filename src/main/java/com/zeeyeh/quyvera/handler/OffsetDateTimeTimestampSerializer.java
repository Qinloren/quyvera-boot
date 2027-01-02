package com.zeeyeh.quyvera.handler;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.time.OffsetDateTime;

/** OffsetDateTime 的毫秒时间戳序列化器。 */
public class OffsetDateTimeTimestampSerializer extends ValueSerializer<OffsetDateTime> {

    @Override
    public void serialize(OffsetDateTime value, JsonGenerator gen, SerializationContext context) {
        gen.writeNumber(value.toInstant().toEpochMilli());
    }
}
