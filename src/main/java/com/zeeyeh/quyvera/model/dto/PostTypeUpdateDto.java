package com.zeeyeh.quyvera.model.dto;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.model.domain.PostType;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子类型更新请求参数
 * @author Qinloren
 * @date 2026/12/26 12:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = PostType.class)
public class PostTypeUpdateDto {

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
}
