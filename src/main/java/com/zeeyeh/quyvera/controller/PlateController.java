package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.ref.PlateRef;
import com.zeeyeh.quyvera.model.dto.plate.PlateCreateDto;
import com.zeeyeh.quyvera.model.dto.plate.PlatePageQueryDto;
import com.zeeyeh.quyvera.model.dto.plate.PlateUpdateDto;
import com.zeeyeh.quyvera.model.vo.PlateRelationVo;
import com.zeeyeh.quyvera.model.vo.PlateVo;
import com.zeeyeh.quyvera.service.PlateService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/12/24 13:39
 */
@RestController
@RequestMapping("/api/plates")
public class PlateController {

    private final PlateService plateService;

    public PlateController(PlateService plateService) {
        this.plateService = plateService;
    }

    /**
     * 分页查询板块
     * @param dto 分页查询参数
     * @return 板块分页查询结果
     */
    @GetMapping
    public PageResult<PlateVo> pageQuery(@Valid @ModelAttribute PlatePageQueryDto dto) {
        return plateService.pageQuery(dto);
    }

    /**
     * 查询关联板块
     * @param plateId 板块Id
     * @return 关联板块列表
     */
    @GetMapping("/{pid}/relations")
    public PlateRelationVo queryRelations(@PathVariable("pid") Long plateId) {
        return plateService.getPlateRelations(plateId);
    }

    /**
     * 查询板块详情
     * @param raw 板块标识
     * @return 板块详情
     */
    @GetMapping("/{plate}")
    public PlateVo detail(@PathVariable("plate") String raw) {
        return plateService.getPlate(PlateRef.parse(raw));
    }

    /**
     * 查询板块URL路径别名是否可用
      * @param slug 板块URL路径别名
     * @return 是否可用
     */
    @GetMapping("/slugs/{slug}/availability")
    public boolean slugAvailability(@PathVariable String slug) {
        return !plateService.existsBySlug(slug);
    }

    /**
     * 创建板块
      * @param dto 板块创建参数
     * @return 板块详情
     */
    @PreAuthorize("hasAuthority('plate:create')")
    @PostMapping
    public PlateVo create(@Valid @RequestBody PlateCreateDto dto) {
        return plateService.createPlate(dto);
    }

    /**
     * 更新板块
      * @param plateId 板块Id
     * @param dto 板块更新参数
     * @return 更新后板块详情
     */
    @PreAuthorize("hasAuthority('plate:update')")
    @PostMapping("/{pid}")
    public PlateVo update(@PathVariable("pid") Long plateId, @Valid @RequestBody PlateUpdateDto dto) {
        return plateService.updatePlate(plateId, dto);
    }

    /**
     * 删除板块
     * @param plateId 板块Id
     */
    @PreAuthorize("hasAuthority('plate:delete')")
    @PostMapping("/{pid}/deletion")
    public void delete(@PathVariable("pid") Long plateId) {
        plateService.deletePlate(plateId);
    }
}
