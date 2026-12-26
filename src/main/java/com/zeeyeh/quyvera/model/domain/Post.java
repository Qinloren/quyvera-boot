package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.PostStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 帖子表
 */
@TableName(value ="qy_posts")
@Data
public class Post implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 
     */
    @TableField(value = "plate_id")
    private Long plateId;

    /**
     * 
     */
    @TableField(value = "title")
    private String title;

    /**
     *
     */
    @TableField(value = "content")
    private String content;

    /**
     * 
     */
    @TableField(value = "summary")
    private String summary;

    /**
     * 
     */
    @TableField(value = "post_type_id")
    private Long postTypeId;

    /**
     * 
     */
    @TableField(value = "status")
    private PostStatus status;

    /**
     * 
     */
    @TableField(value = "is_top")
    private Boolean isTop;

    /**
     * 
     */
    @TableField(value = "is_essence")
    private Boolean isEssence;

    /**
     * 
     */
    @TableField(value = "is_locked")
    private Boolean isLocked;

    /**
     * 
     */
    @TableField(value = "view_count")
    private Long viewCount;

    /**
     * 
     */
    @TableField(value = "like_count")
    private Long likeCount;

    /**
     * 
     */
    @TableField(value = "comment_count")
    private Long commentCount;

    /**
     * 
     */
    @TableField(value = "favorite_count")
    private Long favoriteCount;

    /**
     * 
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;

    /**
     * 
     */
    @TableField(value = "update_time")
    private OffsetDateTime updateTime;

    /**
     * 
     */
    @TableField(value = "deleted")
    @TableLogic(value = "false", delval = "true")
    private Boolean deleted;
}