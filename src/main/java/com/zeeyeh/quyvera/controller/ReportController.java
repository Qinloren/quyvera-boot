package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.report.ReportAdminPageQueryDto;
import com.zeeyeh.quyvera.model.dto.report.ReportCreateDto;
import com.zeeyeh.quyvera.model.dto.report.ReportHandleDto;
import com.zeeyeh.quyvera.model.dto.report.ReportPageQueryDto;
import com.zeeyeh.quyvera.model.vo.ReportAdminVo;
import com.zeeyeh.quyvera.model.vo.ReportVo;
import com.zeeyeh.quyvera.service.ReportService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * @author Qinloren
 * @date 2026/12/29 11:26
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/reports")
    public void createReport(@Valid @RequestBody ReportCreateDto dto) {
        Long reporterId = SecurityUtil.getCurrentUserId();
        reportService.createReport(reporterId, dto);
    }

    @GetMapping("/reports")
    public PageResult<ReportVo> pageMyReports(@Valid @ModelAttribute ReportPageQueryDto dto) {
        Long reporterId = SecurityUtil.getCurrentUserId();
        return reportService.pageMyReports(reporterId, dto);
    }

    @GetMapping("/reports/{rid}")
    public ReportVo getMyReport(@PathVariable("rid") Long reportId) {
        Long reporterId = SecurityUtil.getCurrentUserId();
        return reportService.getMyReport(reporterId, reportId);
    }

    @GetMapping("/admin/reports")
    public PageResult<ReportAdminVo> pageAdminReports(@Valid @ModelAttribute ReportAdminPageQueryDto dto) {
        return reportService.pageAdminReports(dto);
    }

    @GetMapping("/admin/reports/{rid}")
    public ReportAdminVo getAdminReportDetail(@PathVariable("rid") Long reportId) {
        return reportService.getAdminReportDetail(reportId);
    }

    @PostMapping("/admin/reports/{rid}/handle")
    public void handleReport(@PathVariable("rid") Long reportId, @RequestBody @Valid ReportHandleDto dto) {
        Long handlerId = SecurityUtil.getCurrentUserId();
        reportService.handleReport(handlerId, reportId, dto);
    }
}
