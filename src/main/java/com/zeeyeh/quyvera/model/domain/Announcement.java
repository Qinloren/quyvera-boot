package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.AnnouncementStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 公告表
 */
@TableName(value ="qy_announcements")
@Data
public class Announcement implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 公告Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 公告标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 公告内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 状态
     */
    @TableField(value = "status")
    private AnnouncementStatus status;

    /**
     * 是否置顶
     */
    @TableField(value = "is_top")
    private Boolean isTop;

    /**
     * 发布者Id
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 发布时间
     */
    @TableField(value = "published_time")
    private OffsetDateTime publishedTime;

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