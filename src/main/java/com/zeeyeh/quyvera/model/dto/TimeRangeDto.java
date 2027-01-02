package com.zeeyeh.quyvera.model.dto;

import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 时间范围请求参数
 * @author Qinloren
 * @date 2026/12/26 13:06
 */
@Data
public class TimeRangeDto {
    /**
     * 开始时间
     */
    @JsonTimestamp
    private OffsetDateTime startTime;

    /**
     * 结束时间
     */
    @JsonTimestamp
    private OffsetDateTime endTime;

    /**
     * 校验时间范围
     */
    @AssertTrue(message = "开始时间不能晚于结束时间")
    public  boolean isValidRange() {
        return startTime == null || endTime == null || !startTime.isAfter(endTime);
    }
}
