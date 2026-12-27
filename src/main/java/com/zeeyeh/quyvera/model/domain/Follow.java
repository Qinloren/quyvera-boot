package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 关注表
 */
@TableName(value ="qy_follows")
@Data
public class Follow implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关注Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 关注者
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 被关注者
     */
    @TableField(value = "follow_user_id")
    private Long followUserId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;
}