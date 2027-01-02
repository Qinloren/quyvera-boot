package com.zeeyeh.quyvera.annotations;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.zeeyeh.quyvera.handler.OffsetDateTimeTimestampDeserializer;
import com.zeeyeh.quyvera.handler.OffsetDateTimeTimestampSerializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.*;

/** 将 OffsetDateTime 序列化为 Unix 毫秒时间戳。 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@JacksonAnnotationsInside
@JsonSerialize(using = OffsetDateTimeTimestampSerializer.class)
@JsonDeserialize(using = OffsetDateTimeTimestampDeserializer.class)
public @interface JsonTimestamp {
}