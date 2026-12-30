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
//@PreAuthorize("hasRole('ADMIN')")
public class PluginController {

    private static final String PLUGIN_ID_PATTERN = "^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$";
    private final PluginService pluginService;

    public PluginController(PluginService pluginService) {
        this.pluginService = pluginService;
    }

    /**
     * 从本地安装插件。
     */
    @PostMapping(value = "/install/local", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PluginVo installFromLocal(@RequestPart("file") MultipartFile file) {
        Long operatorId = SecurityUtil.getCurrentUserId();
        return pluginService.install(operatorId, file);
    }

    /**
     * 导入插件解密密钥。
     */
    @PostMapping("/keys/encryption")
    public void registerEncryptionKey(@Valid @RequestBody PluginKeyRegisterDto dto) {
        pluginService.registerEncryptionKey(dto.getPluginId(), dto.getKeyId(), dto.getCryptoVersion(), dto.getEncoded());
    }

    /**
     * 导入插件可信签名公钥。
     */
    @PostMapping("/keys/trust")
    public void registerTrustedKey(@Valid @RequestBody PluginKeyRegisterDto dto) {
        pluginService.registerTrustedKey(dto.getPluginId(), dto.getKeyId(), dto.getCryptoVersion(), dto.getEncoded());
    }

    /**
     * 启用插件。
     */
    @PostMapping("/{pid}/enable")
    public void enable(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        pluginService.enable(pluginId);
    }

    /**
     * 禁用插件。
     */
    @PostMapping("/{pid}/disable")
    public void disable(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        pluginService.disable(pluginId);
    }

    /**
     * 重新加载插件。
     */
    @PostMapping("/{pid}/reload")
    public void reload(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        pluginService.reload(pluginId);
    }

    /**
     * 卸载插件。
     */
    @PostMapping("/{pid}/uninstall")
    public void uninstall(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        pluginService.uninstall(pluginId);
    }

    /**
     * 获取插件详情。
     */
    @GetMapping("/{pid}")
    public PluginVo getPlugin(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.getPlugin(pluginId);
    }

    /**
     * 分页查询插件。
     */
    @GetMapping("/page")
    public PageResult<PluginVo> pageQuery(@Valid @ModelAttribute PluginPageQueryDto dto) {
        return pluginService.pageQuery(dto);
    }

    /**
     * 判断插件是否已安装。
     */
    @GetMapping("/{pid}/installed")
    public boolean isInstalled(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.isInstalled(pluginId);
    }

    /**
     * 判断插件是否已启用。
     */
    @GetMapping("/{pid}/enabled")
    public boolean isEnabled(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        return pluginService.isEnabled(pluginId);
    }

    /**
     * 同步指定插件运行状态。
     */
    @PostMapping("/{pid}/synchronize")
    public void synchronize(@PathVariable("pid") @Pattern(regexp = PLUGIN_ID_PATTERN) String pluginId) {
        pluginService.synchronize(pluginId);
    }

    /**
     * 同步全部插件运行状态。
     */
    @PostMapping("/synchronize")
    public void synchronize() {
        pluginService.synchronize();
    }
}