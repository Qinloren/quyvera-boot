package com.zeeyeh.quyvera.model.vo;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;

import java.time.OffsetDateTime;

/**
 * 帖子类型响应对象
 * @author Qinloren
 * @date 2026/12/26 12:31
 */
public class PostTypeVo {
    /**
     * 类型Id
     */
    @JsonId
    private Long id;

    /**
     * 类型编码
     */
    private String code;

    /**
     * 类型名称
     */
    private String name;

    /**
     * 类型描述
     */
    private String description;

    /**
     * 详情页模板标识
     */
    private String templateKey;

    /**
     * 类型扩展配置
     */
    private JSONObject config;

    /**
     * 排序编号
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    @JsonTimestamp
    private OffsetDateTime updateTime;
}
