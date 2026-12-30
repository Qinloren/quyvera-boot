package com.zeeyeh.quyvera.model.vo;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.model.enums.PluginStatus;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 插件响应对象
 * @author Qinloren
 * @date 2026/12/30 14:01
 */
@Data
public class PluginVo {

    /**
     * 插件Id
     */
    private Long id;

    /**
     * 插件业务Id
     */
    private String pluginId;

    /**
     * 插件名称
     */
    private String name;

    /**
     * 插件描述
     */
    private String description;

    /**
     * 插件作者
     */
    private JSONObject author;

    /**
     * 插件版本号
     */
    private String version;

    /**
     * 插件Api版本号
     */
    private String apiVersion;

    /**
     * 插件主类
     */
    private String mainClass;

    /**
     * 插件状态
     */
    private PluginStatus status;

    /**
     * 是否安装
     */
    private Boolean installed;

    /**
     * 安装者Id
     */
    private Long installerId;

    /**
     * 最新运行错误
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    private OffsetDateTime updateTime;
}
