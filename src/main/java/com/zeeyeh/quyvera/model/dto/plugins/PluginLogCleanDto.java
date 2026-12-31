package com.zeeyeh.quyvera.model.dto.plugins;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 插件历史日志清理参数。
 * @author Qinloren
 * @date 2026/12/31 18:41
 */
@Data
public class PluginLogCleanDto {

    @NotNull(message = "清理截止时间不能为空")
    @Past(message = "清理截止时间必须早于当前时间")
    private OffsetDateTime beforeTime;
}