package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 板块关联响应对象
 * @author Qinloren
 * @date 2026/12/24 12:21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlateRelationVo {

    /**
     * 当前板块
     */
    private PlateVo current;

    /**
     * 父级板块
     */
    private List<PlateVo> ancestors;

    /**
     * 子级板块
     */
    private List<PlateVo> children;
}
