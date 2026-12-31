package com.zeeyeh.quyvera.controller;

import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.dto.plugins.PluginKeyRegisterDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginPageQueryDto;
import com.zeeyeh.quyvera.model.vo.PluginVo;
import com.zeeyeh.quyvera.service.PluginService;
import com.zeeyeh.quyvera.util.SecurityUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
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

    private static final String PLUGIN_ID_PATTERN =
            "^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$";

    private final PluginService pluginService;

    public PluginController(PluginService pluginService) {
        this.pluginService = pluginService;
    }

    /**
     * 从本地安装插件。
     *
     * @param file 插件分发包文件
     * @return 已安装插件信息
     */
    @PostMapping(
            value = "/install/local",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PluginVo installFromLocal(@RequestPart("file") MultipartFile file) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return pluginService.install(operatorId, file);
    }

    /**
     * 导入插件解密密钥。
     *
     * @param dto 密钥注册参数
     */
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
     *
     * @param dto 密钥注册参数
     */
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
     *
     * @param pluginId 插件Id
     */
    @PostMapping("/{pid}/enable")
    public void enable(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.enable(operatorId, pluginId);
    }

    /**
     * 禁用插件。
     *
     * @param pluginId 插件Id
     */
    @PostMapping("/{pid}/disable")
    public void disable(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.disable(operatorId, pluginId);
    }

    /**
     * 重新加载插件。
     *
     * @param pluginId 插件Id
     */
    @PostMapping("/{pid}/reload")
    public void reload(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.reload(operatorId, pluginId);
    }

    /**
     * 卸载插件。
     *
     * @param pluginId 插件Id
     */
    @PostMapping("/{pid}/uninstall")
    public void uninstall(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.uninstall(operatorId, pluginId);
    }

    /**
     * 获取插件详情。
     *
     * @param pluginId 插件Id
     * @return 插件信息
     */
    @GetMapping("/{pid}")
    public PluginVo getPlugin(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.getPlugin(pluginId);
    }

    /**
     * 分页查询插件。
     *
     * @param dto 插件分页查询参数
     * @return 插件分页结果
     */
    @GetMapping("/page")
    public PageResult<PluginVo> pageQuery(@Valid @ModelAttribute PluginPageQueryDto dto) {
        return pluginService.pageQuery(dto);
    }

    /**
     * 判断插件是否已安装。
     *
     * @param pluginId 插件Id
     * @return 是否已安装
     */
    @GetMapping("/{pid}/installed")
    public boolean isInstalled(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.isInstalled(pluginId);
    }

    /**
     * 判断插件是否已启用。
     *
     * @param pluginId 插件Id
     * @return 是否已启用
     */
    @GetMapping("/{pid}/enabled")
    public boolean isEnabled(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.isEnabled(pluginId);
    }

    /**
     * 同步指定插件运行状态。
     *
     * @param pluginId 插件Id
     */
    @PostMapping("/{pid}/synchronize")
    public void synchronize(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.synchronize(operatorId, pluginId);
    }

    /**
     * 同步全部插件运行状态。
     */
    @PostMapping("/synchronize")
    public void synchronize() {
        Long operatorId = SecurityUtil.getCurrentUserId();
        pluginService.synchronize(operatorId);
    }
}