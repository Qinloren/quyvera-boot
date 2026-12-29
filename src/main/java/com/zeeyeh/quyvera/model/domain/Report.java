package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.ReportReasonType;
import com.zeeyeh.quyvera.model.enums.ReportStatus;
import com.zeeyeh.quyvera.model.enums.ReportTargetType;
import com.zeeyeh.quyvera.model.vo.ReportAdminVo;
import com.zeeyeh.quyvera.model.vo.ReportVo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 举报表
 */
@TableName(value ="qy_report")
@Data
@AutoMapper(target = ReportVo.class)
@AutoMapper(target = ReportAdminVo.class)
public class Report implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 举报Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 举报者Id
     */
    @TableField(value = "reporter_id")
    private Long reporterId;

    /**
     * 目标类型
     */
    @TableField(value = "target_type")
    private ReportTargetType targetType;

    /**
     * 目标Id
     */
    @TableField(value = "target_id")
    private Long targetId;

    /**
     * 原因类型
     */
    @TableField(value = "reason_type")
    private ReportReasonType reasonType;

    /**
     * 补充说明
     */
    @TableField(value = "description")
    private String description;

    /**
     * 处理状态
     */
    @TableField(value = "status")
    private ReportStatus status;

    /**
     * 审核管理员Id
     */
    @TableField(value = "handler_id")
    private Long handlerId;

    /**
     * 审核备注
     */
    @TableField(value = "handle_remark")
    private String handleRemark;

    /**
     * 审核时间
     */
    @TableField(value = "handled_time")
    private OffsetDateTime handledTime;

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