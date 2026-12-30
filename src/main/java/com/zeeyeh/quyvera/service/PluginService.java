package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Plugin;
import com.zeeyeh.quyvera.model.dto.plugins.PluginPageQueryDto;
import com.zeeyeh.quyvera.model.vo.PluginVo;

/**
 * 插件表 Service服务接口
* @author Qinloren
* @date 2026-12-30 13:59:07
*/
public interface PluginService extends IService<Plugin> {

    /**
     * 启用插件
     * @param pluginId 插件Id
     */
    void enable(String pluginId);

    /**
     * 禁用插件
     * @param pluginId 插件Id
     */
    void disable(String pluginId);

    /**
     * 重新加载插件
     * @param pluginId 插件Id
     */
    void reload(String pluginId);

    /**
     * 卸载插件
     * @param pluginId 插件Id
     */
    void uninstall(String pluginId);

    /**
     * 根据插件Id获取插件
     * @param pluginId 插件Id
     * @return 插件
     */
    Plugin getByPluginId(String pluginId);

    /**
     * 根据插件Id获取插件
     * @param pluginId 插件Id
     * @return 插件
     */
    PluginVo getPlugin(String pluginId);

    /**
     * 分页查询插件
     * @param dto 分页查询参数
     * @return 插件分页结果
     */
    PageResult<PluginVo> pageQuery(PluginPageQueryDto dto);

    /**
     * 判断插件是否已安装
     * @param pluginId 插件Id
     * @return 是否已安装
     */
    boolean isInstalled(String pluginId);

    /**
     * 判断插件是否已启用
     * @param pluginId 插件Id
     * @return 是否已启用
     */
    boolean isEnabled(String pluginId);

    /**
     * 同步插件运行状态
     * @param pluginId 插件Id
     */
    void synchronize(String pluginId);

    /**
     * 同步所有插件运行状态
     */
    void synchronize();
}
