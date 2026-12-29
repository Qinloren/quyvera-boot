package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Report;
import com.zeeyeh.quyvera.model.dto.report.ReportAdminPageQueryDto;
import com.zeeyeh.quyvera.model.dto.report.ReportCreateDto;
import com.zeeyeh.quyvera.model.dto.report.ReportHandleDto;
import com.zeeyeh.quyvera.model.dto.report.ReportPageQueryDto;
import com.zeeyeh.quyvera.model.vo.ReportAdminVo;
import com.zeeyeh.quyvera.model.vo.ReportVo;

/**
 * 举报表 Service服务接口
* @author Administrator
* @date 2026-12-28 18:08:14
*/
public interface ReportService extends IService<Report> {

    /**
     * 提交举报
     *
     * @param reporterId 举报者ID
     * @param dto 举报信息
     */
    void createReport(Long reporterId, ReportCreateDto dto);

    /**
     * 分页查询自己的举报记录
     *
     * @param reporterId 举报者ID
     * @param dto 分页查询条件
     * @return 举报记录分页
     */
    PageResult<ReportVo> pageMyReports(Long reporterId, ReportPageQueryDto dto);

    /**
     * 查询自己的举报详情
     *
     * @param reporterId 举报者ID
     * @param reportId 举报记录ID
     * @return 举报详情
     */
    ReportVo getMyReport(Long reporterId, Long reportId);

    /**
     * 管理员分页查询举报记录
     *
     * @param dto 分页查询条件
     * @return 举报记录分页
     */
    PageResult<ReportAdminVo> pageAdminReports(ReportAdminPageQueryDto dto);

    /**
     * 管理员查询举报详情
     *
     * @param reportId 举报记录ID
     * @return 举报详情
     */
    ReportAdminVo getAdminReportDetail(Long reportId);

    /**
     * 管理员处理举报
     *
     * @param handlerId 审核管理员ID
     * @param reportId 举报记录ID
     * @param dto 举报处理信息
     */
    void handleReport(Long handlerId, Long reportId, ReportHandleDto dto);
}