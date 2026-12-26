package com.zeeyeh.quyvera.util.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Plate;
import com.zeeyeh.quyvera.model.domain.ref.PlateRef;

/**
 * @author Qinloren
 * @date 2026/12/24 12:44
 */
public class PlateRefQuery {
    private PlateRefQuery() {
    }

    public static LambdaQueryWrapper<Plate> build(PlateRef ref) {
        LambdaQueryWrapper<Plate> query = new LambdaQueryWrapper<>();
        switch (ref) {
            case PlateRef.ByPlateId p -> query.eq(Plate::getId, p.plateId());
            case PlateRef.ByPlateSlug p -> query.eq(Plate::getSlug, p.slug());
            case PlateRef.ByPlateName p -> query.eq(Plate::getName, p.name());
            default -> throw new BusinessException(ErrorCode.PLATE_NOT_SUPPORT_REF);
        }
        return query;
    }
}
