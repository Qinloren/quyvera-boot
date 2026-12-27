package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Plate;
import com.zeeyeh.quyvera.model.domain.ref.PlateRef;
import com.zeeyeh.quyvera.model.dto.plate.PlateCreateDto;
import com.zeeyeh.quyvera.model.dto.plate.PlatePageQueryDto;
import com.zeeyeh.quyvera.model.dto.plate.PlateUpdateDto;
import com.zeeyeh.quyvera.model.enums.PlateStatType;
import com.zeeyeh.quyvera.model.vo.PlateRelationVo;
import com.zeeyeh.quyvera.model.vo.PlateVo;

import java.time.OffsetDateTime;


/**
 * 板块表 Service 服务接口
 * @author Qinloren
 * @date  2026-12-23 22:12:01
 */
public interface PlateService extends IService<Plate> {

    /**
     * 创建板块
     * @param dto 板块创建参数
     * @return 板块信息
     */
    PlateVo createPlate(PlateCreateDto dto);

    /**
     * 更新板块
     * @param plateId 板块ID
     * @param dto 板块更新参数
     * @return 板块信息
     */
    PlateVo updatePlate(Long plateId, PlateUpdateDto dto);

    /**
     * 删除板块
     * @param plateId 板块Id
     */
    void deletePlate(Long plateId);

    /**
     * 分页查询板块
      * @param dto 板块分页查询参数
     * @return 板块信息
     */
    PageResult<PlateVo> pageQuery(PlatePageQueryDto dto);

    /**
     * 获取板块关联信息
     * @param plateId 板块Id
     * @return 板块关联信息
     */
    PlateRelationVo getPlateRelations(Long plateId);

    /**
     * 根据板块引用获取板块
     * @param ref 板块引用
     * @return 板块信息
     */
    PlateVo getPlate(PlateRef ref);

    /**
     * 获取板块Id
     * @param ref 板块标识
     * @return 板块Id
     */
    Long requirePlateId(PlateRef ref);

    /**
     * 检查URL路径别名是否可用
     * @param slug URL路径别名
     * @return 是否可用
     */
    boolean existsBySlug(String slug);

    /**
     * 更新板块最后帖子信息
      * @param plateId 板块Id
     * @param postTitle 帖子标题
     * @param postTime 帖子时间
     */
    void updateLastPost(Long plateId, String postTitle, OffsetDateTime postTime);

    /**
     * 增加板块统计信息
     * @param plateId 板块Id
     * @param type 统计类型
     */
    void incrementStatCount(Long plateId, PlateStatType type);

    /**
     * 减少板块统计信息
     * @param plateId 板块Id
     * @param type 统计类型
     */
    void decrementStatCount(Long plateId, PlateStatType type);
}
