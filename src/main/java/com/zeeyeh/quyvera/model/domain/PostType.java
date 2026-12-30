package com.zeeyeh.quyvera.model.domain;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 帖子类型表
 */
@TableName(value ="qy_post_types")
@Data
public class PostType implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 类型Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 类型编码
     */
    @TableField(value = "code")
    private String code;

    /**
     * 类型名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 类型描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * 详情页模板标识
     */
    @TableField(value = "template_key")
    private String templateKey;

    /**
     * 类型扩展配置
     */
//    @TableField(value = "config", typeHandler = Fastjson2JsonbTypeHandler.class)
    @TableField(value = "config", typeHandler = FastjsonTypeHandler.class)
    private JSONObject config;

    /**
     * 排序编号
     */
    @TableField(value = "sort_order")
    private Integer sortOrder;

    /**
     * 是否启用
     */
    @TableField(value = "enabled")
    private Boolean enabled;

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

    /**
     * 是否删除
     */
    @TableField(value = "deleted")
    private Boolean deleted;
}