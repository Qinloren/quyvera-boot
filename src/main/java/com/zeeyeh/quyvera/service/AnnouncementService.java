package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.Announcement;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementCreateDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementPageQueryDto;
import com.zeeyeh.quyvera.model.dto.announcement.AnnouncementUpdateDto;
import com.zeeyeh.quyvera.model.vo.AnnouncementVo;

import java.util.List;

/**
 * 公告表 Service服务接口
 * @author Qinloren
 * @date  2026-12-27 22:09:21
 */
public interface AnnouncementService extends IService<Announcement> {

    /**
     * 创建公告
      * @param dto 公告创建参数
     * @return 公告详情
     */
    AnnouncementVo createAnnouncement(AnnouncementCreateDto dto);

    /**
     * 更新公告
      * @param announcementId 公告Id
     * @param dto 公告更新参数
     * @return 公告详情
     */
    AnnouncementVo updateAnnouncement(Long announcementId, AnnouncementUpdateDto dto);

    /**
     * 删除公告
      * @param announcementId 公告Id
     */
    void deleteAnnouncement(Long announcementId);

    /**
     * 获取公告详情
      * @param announcementId 公告Id
     * @return 公告详情
     */
    AnnouncementVo getAnnouncement(Long announcementId);

    /**
     * 撤销公告
      * @param announcementId 公告Id
     */
    void withdrawnAnnouncement(Long announcementId);

    /**
     * 发布公告
     * @param announcementId 公告Id
     */
    void publishAnnouncement(Long announcementId);

    /**
     * 设置公告置顶
     * @param announcementId 公告Id
      * @param isTop 是否置顶
     */
    void setAnnouncementTop(Long announcementId, Boolean isTop);

    /**
     * 分页查询公告
      * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<AnnouncementVo> pageQueryAnnouncement(AnnouncementPageQueryDto dto);

    /**
     * 分页查询已发布公告
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<AnnouncementVo> pageQueryPublishedAnnouncement(AnnouncementPageQueryDto dto);

    /**
     * 获取最新公告列表
     * @param limit 数量
     * @return 公告列表
     */
    List<AnnouncementVo> listLatestAnnouncement(Integer limit);
}
