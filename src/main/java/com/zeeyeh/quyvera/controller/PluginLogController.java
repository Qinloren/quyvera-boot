package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogCleanDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogPageQueryDto;
import com.zeeyeh.quyvera.model.vo.PluginLogQueueStatusVo;
import com.zeeyeh.quyvera.model.vo.PluginLogVo;
import com.zeeyeh.quyvera.plugin.logging.BufferedPluginLogSink;
import com.zeeyeh.quyvera.service.PluginLogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 插件操作及运行日志管理接口。
 * @author Qinloren
 * @date 2026/12/31 18:42
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/plugins/logs")
public class PluginLogController {

    private final PluginLogService pluginLogService;
    private final BufferedPluginLogSink logSink;

    /**
     * 获取日志详情。
     *
     * @param id 日志Id
     * @return 日志详情
     */
    @PreAuthorize("hasAuthority('plugin:log:query')")
    @GetMapping("/{id}")
    public PluginLogVo getLog(@PathVariable @Positive Long id) {
        return pluginLogService.getLog(id);
    }

    /**
     * 分页查询插件日志。
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    @PreAuthorize("hasAuthority('plugin:log:query')")
    @GetMapping("/page")
    public PageResult<PluginLogVo> pageQuery(@Valid @ModelAttribute PluginLogPageQueryDto dto) {
        return pluginLogService.pageQuery(dto);
    }

    /**
     * 查询指定链路的日志。
     *
     * @param traceId 链路Id
     * @return 日志列表
     */
    @PreAuthorize("hasAuthority('plugin:log:query')")
    @GetMapping("/traces/{tid}")
    public List<PluginLogVo> listByTraceId(@PathVariable("tid") @NotBlank @Size(max = 64) String traceId) {
        return pluginLogService.listByTraceId(traceId);
    }

    /**
     * 获取异步日志队列状态。
     *
     * @return 队列运行状态
     */
    @PreAuthorize("hasAuthority('plugin:log:queue:query')")
    @GetMapping("/queue/status")
    public PluginLogQueueStatusVo getQueueStatus() {
        return new PluginLogQueueStatusVo(logSink.getPendingCount(), logSink.getDroppedCount(), logSink.getFailedCount());
    }

    /**
     * 清理过期的非管理审计日志。
     *
     * @param dto 清理条件
     * @return 清理数量
     */
    @PreAuthorize("hasAuthority('plugin:log:clean')")
    @PostMapping("/clean")
    public long cleanExpiredLogs(@Valid @RequestBody PluginLogCleanDto dto) {
        return pluginLogService.cleanExpiredLogs(dto.getBeforeTime());
    }
}