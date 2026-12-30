package com.zeeyeh.quyvera.model.dto.plugins;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * 插件密钥导入参数。
 * @author Qinloren
 * @date 2026/12/30 21:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginKeyRegisterDto {

    /**
     * 插件业务ID。
     */
    @NotBlank(message = "插件ID不能为空")
    @Pattern(
            regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$",
            message = "插件ID格式不合法"
    )
    private String pluginId;

    /**
     * 密钥ID。
     */
    @NotBlank(message = "密钥ID不能为空")
    @Pattern(
            regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$",
            message = "密钥ID格式不合法"
    )
    private String keyId;

    /**
     * 密码学协议版本。
     */
    @Builder.Default
    @NotNull(message = "密码学协议版本不能为空")
    @Positive(message = "密码学协议版本必须大于0")
    private Integer cryptoVersion = 1;

    /**
     * Base64编码的密钥内容。
     */
    @ToString.Exclude
    @NotBlank(message = "密钥内容不能为空")
    @Size(max = 16384, message = "密钥内容超过允许的长度")
    private String encoded;
}