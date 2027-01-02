package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.PlateStatus;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 板块响应对象
 * @author Qinloren
 * @date 2026/12/23 22:18
 */
@Data
public class PlateVo {

    /**
     * 板块Id
     */
    @JsonId
    private Long id;

    /**
     * 父板块Id,0=顶级
     */
    @JsonId
    private Long parentId;

    /**
     * 版块名称
     */
    private String name;

    /**
     * 板块描述
     */
    private String description;

    /**
     * URL别名
     */
    private String slug;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序编号
     */
    private Integer order;

    /**
     * 板块状态
     */
    private PlateStatus status;

    /**
     * 板块元数据
     */
    private PlateMetaVo meta;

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
