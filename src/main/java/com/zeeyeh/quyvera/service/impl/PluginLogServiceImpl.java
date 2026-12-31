package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.convert.PluginLogConvert;
import com.zeeyeh.quyvera.mapper.PluginLogMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.PluginLog;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogCreateDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogPageQueryDto;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.vo.PluginLogVo;
import com.zeeyeh.quyvera.service.PluginLogService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import com.zeeyeh.quyvera.util.query.TimeRangeQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * 插件操作及运行日志表 Service服务接口实现
* @author Qinloren
* @date 2026-12-31 11:58:31
*/
@Service
@Validated
public class PluginLogServiceImpl extends ServiceImpl<PluginLogMapper, PluginLog> implements PluginLogService {

    private static final int BATCH_SIZE = 200;

    private static final int MAX_BATCH_SIZE = 1000;

    private static final int MAX_TRACE_LOGS = 1000;

    private static final int MAX_METADATA_LENGTH = 16384;

    private final Snowflake snowflake;

    private final PluginLogConvert pluginLogConvert;

    private final Map<String, SFunction<PluginLog, ?>> sortFields = Map.of(
            "id", PluginLog::getId,
            "duration", PluginLog::getDuration,
            "createTime", PluginLog::getCreateTime
    );

    public PluginLogServiceImpl(Snowflake snowflake, PluginLogConvert pluginLogConvert) {
        this.snowflake = snowflake;
        this.pluginLogConvert = pluginLogConvert;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void createLog(PluginLogCreateDto dto) {
        PluginLog pluginLog = buildEntity(dto);
        BusinessAsserts.check(!this.save(pluginLog), ErrorCode.PLUGIN_LOG_CREATE_FAILED);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void createLogs(List<PluginLogCreateDto> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            return;
        }
        BusinessAsserts.check(dtoList.size() > MAX_BATCH_SIZE, ErrorCode.PLUGIN_LOG_CREATE_EXCEED_LIMIT);
        List<PluginLog> logs = dtoList.stream()
                .map(this::buildEntity)
                .toList();
        BusinessAsserts.check(!this.saveBatch(logs, BATCH_SIZE), ErrorCode.PLUGIN_LOG_BATCH_CREATE_FAILED);
    }

    @Override
    public PluginLogVo getLog(Long id) {
        BusinessAsserts.check(id == null || id <= 0, ErrorCode.PLUGIN_LOG_ILLEGAL_ID);
        PluginLog pluginLog = this.getById(id);
        BusinessAsserts.check(pluginLog == null, ErrorCode.PLUGIN_LOG_NOT_EXIST);
        return pluginLogConvert.toVo(pluginLog);
    }

    @Override
    public PageResult<PluginLogVo> pageQuery(PluginLogPageQueryDto dto) {
        LambdaQueryWrapper<PluginLog> wrapper = buildQueryWrapper(dto);
        Page<PluginLog> pluginLogPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        Page<PluginLog> page = this.page(pluginLogPage, wrapper);
        List<PluginLogVo> list = pluginLogConvert.toVoList(page.getRecords());
        return new PageResult<>(
                list,
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getCurrent() == 1,
                page.getCurrent() >= page.getPages(),
                page.hasPrevious(),
                page.hasNext()
        );
    }

    @Override
    public List<PluginLogVo> listByTraceId(String traceId) {
        BusinessAsserts.check(StrUtil.isBlank(traceId) || traceId.length() > 64, ErrorCode.PLUGIN_LOG_ILLEGAL_TRACE_ID);
        Page<PluginLog> page = new Page<>(1, MAX_TRACE_LOGS, false);
        LambdaQueryWrapper<PluginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PluginLog::getTraceId, traceId)
                .orderByAsc(PluginLog::getCreateTime)
                .orderByAsc(PluginLog::getId);
        return pluginLogConvert.toVoList(this.page(page, wrapper).getRecords());
    }

    @Override
    public long cleanExpiredLogs(OffsetDateTime beforeTime) {
        BusinessAsserts.check(beforeTime == null || beforeTime.isAfter(OffsetDateTime.now()), ErrorCode.PLUGIN_LOG_ILLEGAL_TIME);
        LambdaQueryWrapper<PluginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(PluginLog::getCreateTime, beforeTime)
                .ne(PluginLog::getSource, PluginLogSource.MANAGEMENT);
        return this.baseMapper.delete(wrapper);
    }

    /**
     * 创建插件日志实体。
     *
     * @param dto 日志创建参数
     * @return 插件日志实体
     */
    private PluginLog buildEntity(PluginLogCreateDto dto) {
        PluginLog pluginLog = pluginLogConvert.toEntity(dto);
        pluginLog.setId(snowflake.nextId());
        pluginLog.setCreateTime(dto.getCreateTime() == null ? OffsetDateTime.now() : dto.getCreateTime());
        JSONObject metadata = dto.getMetadata();
        if (metadata == null) {
            pluginLog.setMetadata(new JSONObject());
            return pluginLog;
        }
        String jsonString = metadata.toJSONString();
        BusinessAsserts.check(jsonString.length() > MAX_METADATA_LENGTH, ErrorCode.PLUGIN_LOG_METADATA_EXCEEDS_LIMIT);
        pluginLog.setMetadata(JSONObject.parseObject(jsonString));
        return pluginLog;
    }

    /**
     * 构建插件日志分页查询条件。
     *
     * @param dto 分页查询参数
     * @return 查询条件
     */
    private LambdaQueryWrapper<PluginLog> buildQueryWrapper(PluginLogPageQueryDto dto) {
        LambdaQueryWrapper<PluginLog> wrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(wrapper, dto.getSort(), dto.getOrder(), sortFields);
        wrapper.eq(StrUtil.isNotBlank(dto.getPluginId()), PluginLog::getPluginId, dto.getPluginId())
                .eq(StrUtil.isNotBlank(dto.getPluginVersion()), PluginLog::getPluginVersion, dto.getPluginVersion())
                .eq(dto.getSource() != null, PluginLog::getSource, dto.getSource())
                .eq(dto.getType() != null, PluginLog::getType, dto.getType())
                .eq(dto.getLevel() != null, PluginLog::getLevel, dto.getLevel())
                .eq(dto.getSuccess() != null, PluginLog::getSuccess, dto.getSuccess())
                .eq(dto.getOperatorId() != null, PluginLog::getOperatorId, dto.getOperatorId())
                .eq(StrUtil.isNotBlank(dto.getTraceId()), PluginLog::getTraceId, dto.getTraceId())
                .like(StrUtil.isNotBlank(dto.getKeyword()), PluginLog::getMessage, dto.getKeyword());
        TimeRangeQuery.applyTimeRange(wrapper, PluginLog::getCreateTime, dto.getCreateTime());
        if (!"id".equals(dto.getSort())) {
            wrapper.orderByDesc(PluginLog::getId);
        }
        return wrapper;
    }
}