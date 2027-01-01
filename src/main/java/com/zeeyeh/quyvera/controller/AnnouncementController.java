package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementCreateDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementPageQueryDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementUpdateDto;
import com.zeeyeh.quyvera.model.vo.AnnouncementVo;
import com.zeeyeh.quyvera.service.AnnouncementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/12/28 13:22
 */
@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PreAuthorize("hasAuthority('announcement:create')")
    @PostMapping
    public AnnouncementVo create(@Valid @RequestBody AnnouncementCreateDto dto) {
        return announcementService.createAnnouncement(dto);
    }

    @PreAuthorize("hasAuthority('announcement:update')")
    @PostMapping("/{aid}")
    public AnnouncementVo update(@PathVariable("aid") Long announcementId, @RequestBody AnnouncementUpdateDto dto) {
        return announcementService.updateAnnouncement(announcementId, dto);
    }

    @PreAuthorize("hasAuthority('announcement:delete')")
    @PostMapping("/{aid}/deletion")
    public void delete(@PathVariable("aid") Long announcementId) {
        announcementService.deleteAnnouncement(announcementId);
    }

    @PreAuthorize("hasAuthority('announcement:publish')")
    @PostMapping("/{aid}/publish")
    public void publish(@PathVariable("aid") Long announcementId) {
        announcementService.publishAnnouncement(announcementId);
    }

    @PreAuthorize("hasAuthority('announcement:withdraw')")
    @PostMapping("/{aid}/withdrawn")
    public void withdrawn(@PathVariable("aid") Long announcementId) {
        announcementService.withdrawnAnnouncement(announcementId);
    }

    @PreAuthorize("hasAuthority('announcement:top')")
    @PostMapping("/{aid}/top")
    public void top(@PathVariable("aid") Long announcementId, @RequestParam Boolean isTop) {
        announcementService.setAnnouncementTop(announcementId, isTop);
    }

    @PreAuthorize("hasAuthority('announcement:query')")
    @GetMapping
    public PageResult<AnnouncementVo> pageQuery(@Valid @ModelAttribute AnnouncementPageQueryDto dto) {
        return announcementService.pageQueryAnnouncement(dto);
    }

    @PreAuthorize("hasAuthority('announcement:query')")
    @GetMapping("/{aid}")
    public AnnouncementVo detail(@PathVariable("aid") Long announcementId) {
        return announcementService.getAnnouncement(announcementId);
    }

    @GetMapping("/published")
    public PageResult<AnnouncementVo> published(@Valid @ModelAttribute AnnouncementPageQueryDto dto) {
        return announcementService.pageQueryPublishedAnnouncement(dto);
    }

    @GetMapping("/latest")
    public List<AnnouncementVo> latest(@RequestParam(defaultValue = "5") @Min(value = 1, message = "数量不能小于1") @Max(value = 20, message = "数量不能超过20") Integer limit) {
        return announcementService.listLatestAnnouncement(limit);
    }
}
