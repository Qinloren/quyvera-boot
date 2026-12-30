package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.handler.ListStringTypeHandler;
import com.zeeyeh.quyvera.model.enums.PluginStatus;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 插件表
 */
@TableName(value ="qy_plugins", autoResultMap = true)
@Data
public class Plugin implements Serializable {

    @Serial
    private final static long serialVersionUID = 1L;

    /**
     * 插件Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 插件业务Id
     */
    @TableField(value = "plugin_id")
    private String pluginId;

    /**
     * 插件名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 插件描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * 插件作者
     */
    @TableField(value = "authors", jdbcType = JdbcType.ARRAY, typeHandler = ListStringTypeHandler.class)
    private List<String> authors;

    /**
     * 插件版本号
     */
    @TableField(value = "version")
    private String version;

    /**
     * 插件Api版本号
     */
    @TableField(value = "api_version")
    private String apiVersion;

    /**
     * 插件主类
     */
    @TableField(value = "main_class")
    private String mainClass;

    /**
     * 插件状态
     */
    @TableField(value = "status")
    private PluginStatus status;

    /**
     * 是否安装
     */
    @TableField(value = "installed")
    private Boolean installed;

    /**
     * 安装者Id
     */
    @TableField(value = "installer_id")
    private Long installerId;

    /**
     * 最新运行错误
     */
    @TableField(value = "error_message", updateStrategy = FieldStrategy.ALWAYS)
    private String errorMessage;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private OffsetDateTime updateTime;
}