package com.zeeyeh.quyvera.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Plugin;
import com.zeeyeh.quyvera.model.dto.plugins.PluginConfigUpdateDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginPageQueryDto;
import com.zeeyeh.quyvera.model.vo.PluginConfigVo;
import com.zeeyeh.quyvera.model.vo.PluginVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 插件表 Service服务接口
* @author Qinloren
* @date 2026-12-30 13:59:07
*/
public interface PluginService extends IService<Plugin> {

    /**
     * 安装插件
     * @param operatorId 安装者Id
     * @param file 插件分发包文件
     * @return 已安装插件信息
     */
    PluginVo install(Long operatorId, MultipartFile file);

    /**
     * 导入插件解密密钥
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @param keyId 密钥Id
     * @param cryptoVersion 加密协议版本
     * @param encoded Base64编码的解密密钥
     */
    void registerEncryptionKey(Long operatorId, String pluginId, String keyId, int cryptoVersion, String encoded);

    /**
     * 导入插件可信签名公钥
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @param keyId 密钥Id
     * @param cryptoVersion 加密协议版本
     * @param encoded Base64编码的签名密钥
     */
    void registerTrustedKey(Long operatorId, String pluginId, String keyId, int cryptoVersion, String encoded);

    /**
     * 启用插件
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     */
    void enable(Long operatorId, String pluginId);

    /**
     * 禁用插件
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     */
    void disable(Long operatorId, String pluginId);

    /**
     * 重新加载插件
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     */
    void reload(Long operatorId, String pluginId);

    /**
     * 卸载插件
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     */
    void uninstall(Long operatorId, String pluginId);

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
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     */
    void synchronize(Long operatorId, String pluginId);

    /**
     * 管理员主动同步所有插件运行状态
     * @param operatorId 操作者Id
     */
    void synchronize(Long operatorId);

    /**
     * 宿主启动时自动同步所有插件运行状态
     */
    void synchronize();


    /**
     * 获取插件配置。
     * @param pluginId 插件Id
     * @return 插件配置
     */
    PluginConfigVo getConfig(String pluginId);

    /**
     * 局部更新插件配置。
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @param dto 配置修改参数
     * @return 更新后的插件配置
     */
    PluginConfigVo updateConfig(Long operatorId, String pluginId, PluginConfigUpdateDto dto);

    /**
     * 整体替换插件用户配置。
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @param dto 配置修改参数
     * @return 替换后的插件配置
     */
    PluginConfigVo replaceConfig(Long operatorId, String pluginId, PluginConfigUpdateDto dto);

    /**
     * 恢复插件默认配置。
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @return 重置后的插件配置
     */
    PluginConfigVo resetConfig(Long operatorId, String pluginId);

    /**
     * 重新加载插件磁盘配置。
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @return 重新加载后的插件配置
     */
    PluginConfigVo reloadConfig(Long operatorId, String pluginId);
}
