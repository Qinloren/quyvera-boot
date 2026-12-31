package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.PluginLog;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogCreateDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogPageQueryDto;
import com.zeeyeh.quyvera.model.vo.PluginLogVo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 插件操作及运行日志表 Service服务接口
* @author Qinloren
* @date 2026-12-31 11:58:31
*/
public interface PluginLogService extends IService<PluginLog> {

    /**
     * 创建日志
     *
     * @param dto 日志创建参数
     */
    void createLog(@NotNull @Valid PluginLogCreateDto dto);

    /**
     * 批量创建日志
     * @param dtoList 日志信息列表
     */
    void createLogs(List<@NotNull @Valid PluginLogCreateDto> dtoList);

    /**
     * 获取日志
     * @param plId 日志id
     * @return 日志信息
     */
    PluginLogVo getLog(Long plId);

    /**
     * 分页查询日志
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<PluginLogVo> pageQuery(@NotNull @Valid PluginLogPageQueryDto dto);

    /**
     * 查询日志列表
     * @param traceId 链路追踪Id
     * @return 日志列表
     */
    List<PluginLogVo> listByTraceId(String traceId);

    /**
     * 清理指定时间之前的非管理审计日志
     * @param beforeTime 截止时间
     * @return 删除的日志数量
     */
    long cleanExpiredLogs(OffsetDateTime beforeTime);
}
