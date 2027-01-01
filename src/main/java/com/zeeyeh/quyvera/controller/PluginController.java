package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.plugins.PluginConfigUpdateDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginKeyRegisterDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginPageQueryDto;
import com.zeeyeh.quyvera.model.vo.PluginConfigVo;
import com.zeeyeh.quyvera.model.vo.PluginVo;
import com.zeeyeh.quyvera.service.PluginService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Qinloren
 * @date 2026/12/30 21:17
 */
@Validated
@RestController
@RequestMapping("/api/plugins")
public class PluginController {

    private static final String PLUGIN_ID_PATTERN = "^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$";

    private final PluginService pluginService;

    public PluginController(PluginService pluginService) {
        this.pluginService = pluginService;
    }

    /**
     * 从本地安装插件。
     * @param file 插件分发包文件
     * @return 已安装插件信息
     */
    @PreAuthorize("hasAuthority('plugin:install')")
    @PostMapping(value = "/install/local", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PluginVo installFromLocal(@RequestPart("file") MultipartFile file) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return pluginService.install(operatorId, file);
    }

    /**
     * 导入插件解密密钥。
     * @param dto 密钥注册参数
     */
    @PreAuthorize("hasAuthority('plugin:key:encryption:manage')")
    @PostMapping("/keys/encryption")
    public void registerEncryptionKey(@Valid @RequestBody PluginKeyRegisterDto dto) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.registerEncryptionKey(
                operatorId,
                dto.getPluginId(),
                dto.getKeyId(),
                dto.getCryptoVersion(),
                dto.getEncoded()
        );
    }

    /**
     * 导入插件可信签名公钥。
     * @param dto 密钥注册参数
     */
    @PreAuthorize("hasAuthority('plugin:key:trust:manage')")
    @PostMapping("/keys/trust")
    public void registerTrustedKey(@Valid @RequestBody PluginKeyRegisterDto dto) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.registerTrustedKey(
                operatorId,
                dto.getPluginId(),
                dto.getKeyId(),
                dto.getCryptoVersion(),
                dto.getEncoded()
        );
    }

    /**
     * 启用插件。
     * @param pluginId 插件Id
     */
    @PreAuthorize("hasAuthority('plugin:enable')")
    @PostMapping("/{pid}/enable")
    public void enable(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.enable(operatorId, pluginId);
    }

    /**
     * 禁用插件。
     * @param pluginId 插件Id
     */
    @PreAuthorize("hasAuthority('plugin:disable')")
    @PostMapping("/{pid}/disable")
    public void disable(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.disable(operatorId, pluginId);
    }

    /**
     * 重新加载插件。
     * @param pluginId 插件Id
     */
    @PreAuthorize("hasAuthority('plugin:reload')")
    @PostMapping("/{pid}/reload")
    public void reload(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.reload(operatorId, pluginId);
    }

    /**
     * 卸载插件。
     * @param pluginId 插件Id
     */
    @PreAuthorize("hasAuthority('plugin:uninstall')")
    @PostMapping("/{pid}/uninstall")
    public void uninstall(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.uninstall(operatorId, pluginId);
    }

    /**
     * 获取插件详情。
     * @param pluginId 插件Id
     * @return 插件信息
     */
    @PreAuthorize("hasAuthority('plugin:query')")
    @GetMapping("/{pid}")
    public PluginVo getPlugin(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.getPlugin(pluginId);
    }

    /**
     * 分页查询插件。
     * @param dto 插件分页查询参数
     * @return 插件分页结果
     */
    @PreAuthorize("hasAuthority('plugin:query')")
    @GetMapping("/page")
    public PageResult<PluginVo> pageQuery(@Valid @ModelAttribute PluginPageQueryDto dto) {
        return pluginService.pageQuery(dto);
    }

    /**
     * 判断插件是否已安装。
     * @param pluginId 插件Id
     * @return 是否已安装
     */
    @PreAuthorize("hasAuthority('plugin:query')")
    @GetMapping("/{pid}/installed")
    public boolean isInstalled(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.isInstalled(pluginId);
    }

    /**
     * 判断插件是否已启用。
     * @param pluginId 插件Id
     * @return 是否已启用
     */
    @PreAuthorize("hasAuthority('plugin:query')")
    @GetMapping("/{pid}/enabled")
    public boolean isEnabled(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.isEnabled(pluginId);
    }

    /**
     * 同步指定插件运行状态。
     * @param pluginId 插件Id
     */
    @PreAuthorize("hasAuthority('plugin:synchronize')")
    @PostMapping("/{pid}/synchronize")
    public void synchronize(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.synchronize(operatorId, pluginId);
    }

    /**
     * 同步全部插件运行状态。
     */
    @PreAuthorize("hasAuthority('plugin:synchronize')")
    @PostMapping("/synchronize")
    public void synchronize() {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.synchronize(operatorId);
    }


    /**
     * 获取插件配置。
     * @param pluginId 插件Id
     * @return 插件配置
     */
    @PreAuthorize("hasAuthority('plugin:config:query')")
    @GetMapping("/{pid}/config")
    public ResponseEntity<PluginConfigVo> getConfig(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return configResponse(pluginService.getConfig(pluginId));
    }

    /**
     * 局部更新插件配置。
     * @param pluginId 插件Id
     * @param dto 配置修改参数
     * @return 更新后的插件配置
     */
    @PreAuthorize("hasAuthority('plugin:config:update')")
    @PostMapping("/{pid}/config/update")
    public ResponseEntity<PluginConfigVo> updateConfig(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId, @Valid @RequestBody PluginConfigUpdateDto dto) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return configResponse(pluginService.updateConfig(operatorId, pluginId, dto));
    }

    /**
     * 整体替换插件用户配置。
     * @param pluginId 插件Id
     * @param dto 配置修改参数
     * @return 替换后的插件配置
     */
    @PreAuthorize("hasAuthority('plugin:config:update')")
    @PostMapping("/{pid}/config/replace")
    public ResponseEntity<PluginConfigVo> replaceConfig(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId, @Valid @RequestBody PluginConfigUpdateDto dto) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return configResponse(pluginService.replaceConfig(operatorId, pluginId, dto));
    }

    /**
     * 恢复插件默认配置。
     * @param pluginId 插件Id
     * @return 重置后的插件配置
     */
    @PreAuthorize("hasAuthority('plugin:config:reset')")
    @PostMapping("/{pid}/config/reset")
    public ResponseEntity<PluginConfigVo> resetConfig(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return configResponse(pluginService.resetConfig(operatorId, pluginId));
    }

    /**
     * 重新加载插件配置。
     * @param pluginId 插件Id
     * @return 重新加载后的插件配置
     */
    @PreAuthorize("hasAuthority('plugin:config:reload')")
    @PostMapping("/{pid}/config/reload")
    public ResponseEntity<PluginConfigVo> reloadConfig(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return configResponse(pluginService.reloadConfig(operatorId, pluginId));
    }

    /**
     * 创建禁止缓存的插件配置响应。
     * @param config 插件配置
     * @return HTTP响应
     */
    private ResponseEntity<PluginConfigVo> configResponse(PluginConfigVo config) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(config);
    }
}