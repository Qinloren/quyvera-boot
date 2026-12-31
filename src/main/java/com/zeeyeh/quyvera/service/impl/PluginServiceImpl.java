package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.audit.PluginOperationAuditor;
import com.zeeyeh.quyvera.convert.PluginConvert;
import com.zeeyeh.quyvera.convert.PluginExceptionConverter;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.mapper.PluginMapper;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PageResult;
import com.zeeyeh.quyvera.model.domain.Plugin;
import com.zeeyeh.quyvera.model.dto.plugins.PluginConfigUpdateDto;
import com.zeeyeh.quyvera.model.dto.plugins.PluginPageQueryDto;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import com.zeeyeh.quyvera.model.enums.PluginStatus;
import com.zeeyeh.quyvera.model.vo.PluginConfigVo;
import com.zeeyeh.quyvera.model.vo.PluginVo;
import com.zeeyeh.quyvera.plugin.runtime.PluginRuntime;
import com.zeeyeh.quyvera.plugin.runtime.config.PluginConfigSnapshot;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.lifecycle.PluginState;
import com.zeeyeh.quyvera.service.PluginService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import com.zeeyeh.quyvera.util.query.SortQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * 插件表 Service服务接口实现
 * @author Qinloren
 * @date  2026-12-30 13:59:07
 */
@Slf4j
@Service
public class PluginServiceImpl extends ServiceImpl<PluginMapper, Plugin> implements PluginService {

    private static final String QYP_EXTENSION = ".qyp";
    private static final long MAX_PACKAGE_SIZE = 64L * 1024 * 1024;
    private static final int COPY_BUFFER_SIZE = 8192;
    private static final Pattern PLUGIN_ID_PATTERN = Pattern.compile("[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}");
    private final Object managementLock = new Object();
    private final Snowflake snowflake;
    private final PluginRuntime pluginRuntime;
    private final PluginConvert pluginConvert;
    private final PluginOperationAuditor pluginOperationAuditor;
    private final Map<String, SFunction<Plugin, ?>> sortFields = Map.of(
            "createTime", Plugin::getCreateTime,
            "updateTime", Plugin::getUpdateTime,
            "name", Plugin::getName,
            "pluginId", Plugin::getPluginId
    );
    private final TransactionTemplate transactionTemplate;

    public PluginServiceImpl(Snowflake snowflake, PluginRuntime pluginRuntime, PluginConvert pluginConvert, PluginOperationAuditor pluginOperationAuditor, TransactionTemplate transactionTemplate) {
        this.snowflake = snowflake;
        this.pluginRuntime = pluginRuntime;
        this.pluginConvert = pluginConvert;
        this.pluginOperationAuditor = pluginOperationAuditor;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public PluginVo install(Long operatorId, MultipartFile file) {
        PluginOperationAuditor.OperationContext context = createAuditContext(PluginLogType.INSTALL, operatorId, null, "安装插件");
        return pluginOperationAuditor.execute(context, () -> installInternal(operatorId, file, context));
    }


    /**
     * 执行实际安装操作。
     */
    private PluginVo installInternal(Long operatorId, MultipartFile file, PluginOperationAuditor.OperationContext context) {
        validateOperatorId(operatorId);
        validatePackage(file);
        synchronized (managementLock) {
            Path temporaryFile = null;
            try {
                temporaryFile = Files.createTempFile("quyvera-plugin-", QYP_EXTENSION);
                copyPackage(file, temporaryFile);
                PluginRuntime.PluginInfo pluginInfo = pluginRuntime.install(temporaryFile);
                context.setPluginId(pluginInfo.pluginMeta().id());
                context.setPluginVersion(pluginInfo.pluginMeta().version());
                Plugin plugin;
                try {
                    plugin = persistInfo(pluginInfo, operatorId);
                } catch (RuntimeException e) {
                    throw new BusinessException(ErrorCode.PLUGIN_OPERATION_COMMITTED_SYNC_FAILED, e);
                }
                return pluginConvert.toVo(plugin);
            } catch (IOException e) {
                throw new BusinessException(ErrorCode.PLUGIN_UPLOAD_OR_READ_FAILED, e);
            } catch (RuntimeException e) {
                throw PluginExceptionConverter.convert(e);
            } finally {
                deleteTemporaryFile(temporaryFile);
            }
        }
    }


    @Override
    public void registerEncryptionKey(Long operatorId, String pluginId, String keyId, int cryptoVersion, String encoded) {
        executeAuditedOperation(operatorId, pluginId, PluginLogType.KEY_IMPORT, "导入插件解密密钥", () -> {
            validateKeyArguments(keyId, cryptoVersion, encoded);
            pluginRuntime.registerEncryptionKey(pluginId, keyId, cryptoVersion, encoded.trim());
        });
    }

    @Override
    public void registerTrustedKey(Long operatorId, String pluginId, String keyId, int cryptoVersion, String encoded) {
        executeAuditedOperation(operatorId, pluginId, PluginLogType.TRUST_IMPORT, "导入插件可信签名公钥", () -> {
            validateKeyArguments(keyId, cryptoVersion, encoded);
            pluginRuntime.registerTrustedKey(pluginId, keyId, cryptoVersion, encoded.trim());
        });
    }

    @Override
    public void enable(Long operatorId, String pluginId) {
        executeAuditedOperation(
                operatorId,
                pluginId,
                PluginLogType.ENABLE,
                "启用插件", () -> executeOperation(pluginId, () -> pluginRuntime.enable(pluginId)));
    }

    @Override
    public void disable(Long operatorId, String pluginId) {
        executeAuditedOperation(operatorId, pluginId, PluginLogType.DISABLE, "禁用插件",
                () -> executeOperation(pluginId, () -> pluginRuntime.disable(pluginId)));
    }

    @Override
    public void reload(Long operatorId, String pluginId) {
        executeAuditedOperation(operatorId, pluginId, PluginLogType.RELOAD, "重新加载插件", () -> executeOperation(pluginId, () -> {
                    pluginRuntime.disable(pluginId);
                    pluginRuntime.enable(pluginId);
                }));
    }

    @Override
    public void uninstall(Long operatorId, String pluginId) {
        executeAuditedOperation(
                operatorId,
                pluginId,
                PluginLogType.UNINSTALL,
                "卸载插件", () -> executeOperation(pluginId, () -> pluginRuntime.uninstall(pluginId)));
    }

    @Override
    public Plugin getByPluginId(String pluginId) {
        validatePluginId(pluginId);
        return this.lambdaQuery().eq(Plugin::getPluginId, pluginId).one();
    }

    @Override
    public PluginVo getPlugin(String pluginId) {
        Plugin plugin = getByPluginId(pluginId);
        BusinessAsserts.check(plugin == null, ErrorCode.PLUGIN_NOT_EXIST);
        return pluginConvert.toVo(plugin);
    }

    @Override
    public PageResult<PluginVo> pageQuery(PluginPageQueryDto dto) {
        Page<Plugin> pluginPage = new Page<>(dto.getPageNumber(), dto.getPageSize());
        LambdaQueryWrapper<Plugin> queryChainWrapper = new LambdaQueryWrapper<>();
        SortQuery.applySort(queryChainWrapper, dto.getSort(), dto.getOrder(), sortFields);
        queryChainWrapper.eq(StrUtil.isNotBlank(dto.getPluginId()), Plugin::getPluginId, dto.getPluginId())
                .like(StrUtil.isNotBlank(dto.getName()), Plugin::getName, dto.getName())
                .eq(dto.getStatus() != null, Plugin::getStatus, dto.getStatus())
                .eq(dto.getInstalled() != null, Plugin::getInstalled, dto.getInstalled())
                .eq(dto.getInstallerId() != null, Plugin::getInstallerId, dto.getInstallerId())
                .orderByDesc(Plugin::getId);
        Page<Plugin> page = this.page(pluginPage, queryChainWrapper);
        List<PluginVo> list = pluginConvert.toVoList(page.getRecords());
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
    public boolean isInstalled(String pluginId) {
        validatePluginId(pluginId);
        return pluginRuntime.getPlugin(pluginId).isPresent();
    }

    @Override
    public boolean isEnabled(String pluginId) {
        validatePluginId(pluginId);
        return pluginRuntime.getPlugin(pluginId)
                .map(info -> info.state() == PluginState.ENABLED)
                .orElse(false);
    }

    @Override
    public void synchronize(Long operatorId, String pluginId) {
        executeAuditedOperation(operatorId, pluginId, PluginLogType.SYNCHRONIZE, "同步插件状态", () -> synchronizeInternal(pluginId));
    }

    @Override
    public void synchronize(Long operatorId) {
        PluginOperationAuditor.OperationContext context = createAuditContext(PluginLogType.SYNCHRONIZE, operatorId, null, "同步全部插件状态");
        pluginOperationAuditor.execute(context, () -> {
            validateOperatorId(operatorId);
            synchronizeAllInternal();
        });
    }

    @Override
    public void synchronize() {
        PluginOperationAuditor.OperationContext context = createAuditContext(PluginLogType.SYNCHRONIZE, null, null, "宿主启动自动同步插件状态");
        pluginOperationAuditor.execute(context, this::synchronizeAllInternal);
    }


    @Override
    public PluginConfigVo getConfig(String pluginId) {
        validatePluginId(pluginId);
        synchronized (managementLock) {
            try {
                BusinessAsserts.check(!isInstalled(pluginId), ErrorCode.PLUGIN_NOT_INSTALLED);
                PluginConfigSnapshot snapshot = pluginRuntime.getConfig(pluginId);
                return toConfigVo(pluginId, snapshot);
            } catch (RuntimeException e) {
                throw PluginExceptionConverter.convert(e);
            }
        }
    }

    @Override
    public PluginConfigVo updateConfig(Long operatorId, String pluginId, PluginConfigUpdateDto dto) {
        return executeConfigOperation(operatorId, pluginId, "局部更新插件配置", () -> {
            BusinessAsserts.check(dto == null || dto.getConfig() == null, ErrorCode.PLUGIN_RUNTIME_INVALID_PLUGIN_CONFIG);
            return pluginRuntime.updateConfig(pluginId, dto.getConfig());
        });
    }

    @Override
    public PluginConfigVo replaceConfig(Long operatorId, String pluginId, PluginConfigUpdateDto dto) {
        return executeConfigOperation(operatorId, pluginId, "整体替换插件配置", () -> {
            BusinessAsserts.check(dto == null || dto.getConfig() == null, ErrorCode.PLUGIN_RUNTIME_INVALID_PLUGIN_CONFIG);
            return pluginRuntime.replaceConfig(pluginId, dto.getConfig());
        });
    }

    @Override
    public PluginConfigVo resetConfig(Long operatorId, String pluginId) {
        return executeConfigOperation(operatorId, pluginId, "恢复插件默认配置", () -> pluginRuntime.resetConfig(pluginId));
    }

    @Override
    public PluginConfigVo reloadConfig(Long operatorId, String pluginId) {
        return executeConfigOperation(operatorId, pluginId, "重新加载插件配置", () -> pluginRuntime.reloadConfig(pluginId));
    }

    /**
     * 执行插件配置管理操作。
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @param operationName 操作名称
     * @param operation 配置操作
     * @return 操作后的插件配置
     */
    private PluginConfigVo executeConfigOperation(Long operatorId, String pluginId, String operationName, Supplier<PluginConfigSnapshot> operation) {
        return executeAuditedOperation(operatorId, pluginId, PluginLogType.CONFIG_UPDATE, operationName,
                () -> {
                    BusinessAsserts.check(!isInstalled(pluginId), ErrorCode.PLUGIN_NOT_INSTALLED);
                    PluginConfigSnapshot snapshot = operation.get();
                    return toConfigVo(pluginId, snapshot);
                });
    }


    /**
     * 将运行时配置快照转换为宿主配置视图。
     *
     * @param pluginId 插件Id
     * @param snapshot 配置快照
     * @return 插件配置视图
     */
    private PluginConfigVo toConfigVo(String pluginId, PluginConfigSnapshot snapshot) {
        return new PluginConfigVo(pluginId, snapshot.defaultConfig(), snapshot.customConfig(), snapshot.effectiveConfig());
    }


    /**
     * 同步全部插件的实际运行状态。
     */
    private void synchronizeAllInternal() {
        synchronized (managementLock) {
            List<PluginRuntime.PluginInfo> runtimePlugins = pluginRuntime.listPlugins();
            transactionTemplate.executeWithoutResult(status -> {
                Set<String> installedIds = new HashSet<>();
                for (PluginRuntime.PluginInfo info : runtimePlugins) {
                    installedIds.add(info.pluginMeta().id());
                    persistInfo(info, null);
                }
                List<Plugin> plugins = this.lambdaQuery().eq(Plugin::getInstalled, true).list();
                for (Plugin plugin : plugins) {
                    if (!installedIds.contains(plugin.getPluginId())) {
                        markUninstalled(plugin);
                    }
                }
            });
        }
    }


    /**
     * 创建审计上下文，非法参数不写入受约束的日志字段。
     */
    private PluginOperationAuditor.OperationContext createAuditContext(PluginLogType type, Long operatorId, String pluginId, String operationName) {
        Long auditOperatorId = operatorId != null && operatorId > 0 ? operatorId : null;
        String auditPluginId = isValidPluginId(pluginId) ? pluginId : null;
        return new PluginOperationAuditor.OperationContext(type, auditOperatorId, auditPluginId, operationName);
    }

    /**
     * 串行执行无返回值的插件管理操作并记录审计日志。
     */
    private void executeAuditedOperation(Long operatorId, String pluginId, PluginLogType type, String operationName, Runnable operation) {
        executeAuditedOperation(operatorId, pluginId, type, operationName, () -> {
                    operation.run();
                    return null;
                });
    }

    /**
     * 串行执行带返回值的插件管理操作并记录审计日志。
     * 本方法不要求插件已安装，以支持密钥导入和状态同步。
     * @param operatorId 操作者Id
     * @param pluginId 插件Id
     * @param type 日志类型
     * @param operationName 操作名称
     * @param operation 执行逻辑
     * @param <T> 返回值类型
     * @return 操作结果
     */
    private <T> T executeAuditedOperation(Long operatorId, String pluginId, PluginLogType type, String operationName, Supplier<T> operation) {
        PluginOperationAuditor.OperationContext context = createAuditContext(type, operatorId, pluginId, operationName);
        return pluginOperationAuditor.execute(context, () -> {
            validateOperatorId(operatorId);
            validatePluginId(pluginId);
            synchronized (managementLock) {
                try {
                    pluginRuntime.getPlugin(pluginId).ifPresent(info -> context.setPluginVersion(info.pluginMeta().version()));
                    return operation.get();
                } catch (RuntimeException e) {
                    throw PluginExceptionConverter.convert(e);
                }
            }
        });
    }

    private void validateOperatorId(Long operatorId) {
        BusinessAsserts.check(operatorId == null || operatorId <= 0, ErrorCode.PLUGIN_ILLEGAL_OPERATOR_ID);
    }

    private boolean isValidPluginId(String pluginId) {
        return pluginId != null && PLUGIN_ID_PATTERN.matcher(pluginId).matches();
    }

    private void validatePluginId(String pluginId) {
        BusinessAsserts.check(!isValidPluginId(pluginId), ErrorCode.PLUGIN_ILLEGAL_PLUGIN_ID);
    }

    private void validateKeyArguments(String keyId, int cryptoVersion, String encoded) {
        BusinessAsserts.check(!isValidPluginId(keyId), ErrorCode.PLUGIN_ILLEGAL_KEY_ID);
        BusinessAsserts.check(cryptoVersion <= 0, ErrorCode.PLUGIN_ILLEGAL_CRYPTO_VERSION);
        BusinessAsserts.check(encoded == null || encoded.isBlank() || encoded.length() > 16 * 1024, ErrorCode.PLUGIN_ILLEGAL_KEY_DATA);
    }

    /**
     * 校验上传的插件文件
     * @param file 文件
     */
    private void validatePackage(MultipartFile file) {
        BusinessAsserts.check(file == null || file.isEmpty(), ErrorCode.PLUGIN_QYP_FILE_NOT_NULL);
        String filename = file.getOriginalFilename();
        BusinessAsserts.check(StrUtil.isBlank(filename) || !StrUtil.endWith(filename, QYP_EXTENSION, true), ErrorCode.PLUGIN_TYPE_NOT_SUPPORT);
        long fileSize = file.getSize();
        BusinessAsserts.check(fileSize <= 0 || fileSize > MAX_PACKAGE_SIZE, ErrorCode.PLUGIN_SIZE_EXCEEDS_LIMIT);
    }

    /**
     * 将插件分发包复制到临时文件
     */
    private void copyPackage(MultipartFile file, Path target) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             OutputStream output = Files.newOutputStream(target)) {
            long totalSize = IoUtil.copy(inputStream, output, COPY_BUFFER_SIZE, MAX_PACKAGE_SIZE + 1, null);
            BusinessAsserts.check(totalSize > MAX_PACKAGE_SIZE, ErrorCode.PLUGIN_SIZE_EXCEEDS_LIMIT);
            BusinessAsserts.check(totalSize == 0, ErrorCode.PLUGIN_SIZE_NULL);
        } catch (IORuntimeException e) {
            throw new IOException("插件分发包复制失败", e);
        }
    }

    /**
     * 保存runtime中的插件元数据及运行状态
     * @param info 插件信息
     * @param operatorId 操作者Id
     */
    private Plugin persistInfo(PluginRuntime.PluginInfo info, Long operatorId) {
        PluginMeta pluginMeta = info.pluginMeta();
        Plugin plugin = getByPluginId(pluginMeta.id());
        boolean created = plugin == null;
        if (created) {
            plugin = new Plugin();
            plugin.setId(snowflake.nextId());
            plugin.setPluginId(pluginMeta.id());
            plugin.setCreateTime(OffsetDateTime.now());
        }
        fillMetadata(plugin, pluginMeta);
        plugin.setStatus(PluginStatus.fromState(info.state()));
        plugin.setInstalled(true);
        plugin.setErrorMessage(info.error());
        plugin.setUpdateTime(OffsetDateTime.now());
        if (operatorId != null) {
            plugin.setInstallerId(operatorId);
        }
        boolean success = created ? this.save(plugin) : this.updateById(plugin);
        BusinessAsserts.check(!success, ErrorCode.PLUGIN_RECORD_SYNC_FAILED);
        return plugin;
    }

    /**
     * 填充插件元数据
     * @param plugin 插件实体
     * @param pluginMeta 插件元数据
     */
    private void fillMetadata(Plugin plugin, PluginMeta pluginMeta) {
        plugin.setPluginId(pluginMeta.id());
        plugin.setName(pluginMeta.name());
        plugin.setDescription(pluginMeta.description() == null ? "" : pluginMeta.description());
        plugin.setVersion(pluginMeta.version());
        plugin.setApiVersion(pluginMeta.apiVersion());
        plugin.setMainClass(pluginMeta.mainClass());
        String[] authors = pluginMeta.authors();
        plugin.setAuthors(authors == null ? List.of() : Arrays.asList(authors));
    }

    /**
     * 删除上传阶段产生的临时文件
     * @param file 临时文件
     */
    private void deleteTemporaryFile(Path file) {
        if (file == null) {
            return;
        }
        try {
            FileUtil.del(file);
        } catch (IORuntimeException e) {
            log.warn("插件上传产生的临时文件清理失败", e);
        }
    }


    /**
     * 串行执行插件管理操作并同步实际运行状态。
     * @param pluginId 插件Id
     * @param operation 执行逻辑
     */
    private void executeOperation(String pluginId, Runnable operation) {
        BusinessAsserts.check(!this.isInstalled(pluginId), ErrorCode.PLUGIN_NOT_INSTALLED);
        try {
            operation.run();
        } catch (RuntimeException | LinkageError failure) {
            try {
                synchronizeInternal(pluginId);
            } catch (RuntimeException | LinkageError syncFailure) {
                if (failure != syncFailure) {
                    failure.addSuppressed(syncFailure);
                }
            }
            throw failure;
        }
        try {
            synchronizeInternal(pluginId);
        } catch (RuntimeException e) {
            throw new BusinessException(ErrorCode.PLUGIN_OPERATION_COMMITTED_SYNC_FAILED, e);
        }
    }


    /**
     * 同步指定插件的实际运行状态。
     */
    private void synchronizeInternal(String pluginId) {
        Optional<PluginRuntime.PluginInfo> optional = pluginRuntime.getPlugin(pluginId);
        if (optional.isPresent()) {
            persistInfo(optional.get(), null);
            return;
        }
        Plugin plugin = getByPluginId(pluginId);
        if (plugin != null) {
            markUninstalled(plugin);
        }
    }

    private void markUninstalled(Plugin plugin) {
        BusinessAsserts.check(!this.lambdaUpdate()
                .eq(Plugin::getId, plugin.getId())
                .set(Plugin::getInstalled, false)
                .set(Plugin::getStatus, PluginStatus.UNLOADED)
                .set(Plugin::getErrorMessage, null)
                .set(Plugin::getUpdateTime, OffsetDateTime.now())
                .update(), ErrorCode.PLUGIN_UNLOAD_SYNC_FAILED);
    }
}
