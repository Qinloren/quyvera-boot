package com.zeeyeh.quyvera.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeeyeh.quyvera.model.domain.Plate;
import com.zeeyeh.quyvera.model.enums.PlateStatType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 板块表 Mapper 接口
 * @author Qinloren
 * @date  2026-12-23 22:12:01
 */
@Mapper
public interface PlateMapper extends BaseMapper<Plate> {

    /**
     * 根据板块Id查询祖先板块
      * @param plateId 板块Id
     * @return 祖先板块列表
     */
    List<Plate> selectAncestors(@Param("plateId") Long plateId);

    /**
     * 根据板块Id查询子板块
     * @param plateId 板块Id
     * @return 子板块列表
     */
    List<Plate> selectChildren(@Param("plateId") Long plateId);

    int incrementStatCount(@Param("plateId") Long plateId, @Param("type") PlateStatType type);

    int decrementStatCount(@Param("plateId") Long plateId, @Param("type") PlateStatType type);
}




