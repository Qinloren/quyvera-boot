package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.PlateStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 板块表
 */
@TableName(value ="qy_plates")
@Data
public class Plate implements Serializable {

    @Serial
    private final static long serialVersionUID = 1L;

    /**
     * 板块Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 父板块Id,0=顶级
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 版块名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 板块描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * URL别名
     */
    @TableField(value = "slug")
    private String slug;

    /**
     * 
     */
    @TableField(value = "icon")
    private String icon;

    /**
     * 
     */
    @TableField(value = "sort_order")
    private Integer sortOrder;

    /**
     * 板块状态
     */
    @TableField(value = "status")
    private PlateStatus status;

    /**
     * 帖子数量
     */
    @TableField(value = "post_count")
    private Long postCount;

    /**
     * 今日发帖数
     */
    @TableField(value = "today_post_count")
    private Long todayPostCount;

    /**
     * 最后发帖时间
     */
    @TableField(value = "last_post_time")
    private OffsetDateTime lastPostTime;

    /**
     * 最新帖子标题
     */
    @TableField(value = "last_post_title")
    private String lastPostTitle;

    /**
     * 累计浏览量
     */
    @TableField(value = "view_count")
    private Long viewCount;

    /**
     * 板块版主数
     */
    @TableField(value = "moderator_count")
    private Integer moderatorCount;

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
    @TableLogic(value = "false", delval = "true")
    private Boolean deleted;
}