package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Report;
import com.zeeyeh.quyvera.model.dto.report.ReportCreateDto;
import com.zeeyeh.quyvera.model.vo.ReportAdminVo;
import com.zeeyeh.quyvera.model.vo.ReportVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 举报转换器接口
 * @author Qinloren
 * @date 2026/12/29 10:53
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReportConvert {

    /**
     * 将举报创建请求参数转换为举报数据库实体对象
     * @param dto 举报创建请求参数
     * @return 举报数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reporterId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "handlerId", ignore = true)
    @Mapping(target = "handleRemark", ignore = true)
    @Mapping(target = "handledTime", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    Report toEntity(ReportCreateDto dto);


    /**
     * 将举报数据库实体对象转换为举报响应对象
     * @param report 举报数据库实体对象
     * @return 举报响应对象
     */
    ReportVo toVo(Report report);


    /**
     * 将举报数据库实体对象列表转换为举报响应对象列表
     * @param reports 举报数据库实体对象列表
     * @return 举报响应对象列表
     */
    List<ReportVo> toVoList(List<Report> reports);


    /**
     * 将举报数据库实体对象转换为管理员举报响应对象
     * @param report 举报数据库实体对象
     * @return 管理员举报响应对象
     */
    @Mapping(target = "reporterUsername", ignore = true)
    @Mapping(target = "handlerUsername", ignore = true)
    @Mapping(target = "targetSummary", ignore = true)
    ReportAdminVo toAdminVo(Report report);


    /**
     * 将举报数据库实体对象列表转换为管理员举报响应对象列表
     * @param reports 举报数据库实体对象列表
     * @return 管理员举报响应对象列表
     */
    List<ReportAdminVo> toAdminVoList(List<Report> reports);
}