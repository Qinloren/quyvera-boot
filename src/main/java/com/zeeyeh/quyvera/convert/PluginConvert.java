package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.Plugin;
import com.zeeyeh.quyvera.model.vo.PluginVo;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import java.util.Arrays;
import java.util.List;

/**
 * 插件转换器接口
 * @author Qinloren
 * @date 2026/12/30 14:10
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PluginConvert {

    /**
     * 将插件元数据转换为插件实体
     * @param pluginMeta 插件元数据
     * @return 插件实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pluginId", source = "id")
    @Mapping(target = "authors", qualifiedByName = "stringArrayToListString")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "installed", ignore = true)
    @Mapping(target = "installerId", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    Plugin toEntity(PluginMeta pluginMeta);

    /**
     * 将插件数据库实体对象转换为插件响应对象
      * @param plugin 插件数据库实体对象
      * @return 插件响应对象
     */
    PluginVo toVo(Plugin plugin);

    /**
     * 将插件数据库实体对象列表转换为插件响应对象列表
     * @param plugins 插件数据库实体对象列表
     * @return 插件响应对象列表
     */
    List<PluginVo> toVoList(List<Plugin> plugins);

    @Named("stringArrayToListString")
    default List<String> stringArrayToListString(String[] str) {
        return str == null ? null : Arrays.asList(str);
    }
}
