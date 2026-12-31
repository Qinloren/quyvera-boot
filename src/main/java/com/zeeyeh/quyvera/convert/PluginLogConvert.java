package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.PluginLog;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogCreateDto;
import com.zeeyeh.quyvera.model.vo.PluginLogVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 插件日志转换器
 * @author Qinloren
 * @date 2026/12/31 12:31
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PluginLogConvert {

    /**
     * 将插件日志创建参数转换为插件操作及运行日志数据库实体对象
     * @param dto 插件日志创建参数
     * @return 插件操作及运行日志数据库实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    PluginLog toEntity(PluginLogCreateDto dto);

    /**
     * 将插件操作及运行日志数据库实体对象转换为插件操作及运行日志响应对象
     * @param pluginLog 插件操作及运行日志数据库实体对象
     * @return 插件操作及运行日志响应对象
     */
    PluginLogVo toVo(PluginLog pluginLog);

    /**
     * 将插件操作及运行日志数据库实体对象列表转换为插件操作及运行日志响应对象列表
     * @param pluginLogs 插件操作及运行日志数据库实体对象列表
     * @return 插件操作及运行日志响应对象列表
     */
    List<PluginLogVo> toVoList(List<PluginLog> pluginLogs);
}
