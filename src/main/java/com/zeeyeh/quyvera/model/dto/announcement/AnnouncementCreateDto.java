package com.zeeyeh.quyvera.model.dto.announcement;

import com.zeeyeh.quyvera.model.domain.Announcement;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公告创建请求参数
 * @author Qinloren
 * @date 2026/12/28 12:32
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = Announcement.class)
public class AnnouncementCreateDto {

    /**
     * 公告标题
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 是否置顶
     */
    private Boolean isTop;
}
