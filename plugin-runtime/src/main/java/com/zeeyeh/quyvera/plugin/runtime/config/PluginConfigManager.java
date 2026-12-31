package com.zeeyeh.quyvera.plugin.runtime.config;

import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifestReader;
import com.zeeyeh.quyvera.plugin.runtime.util.StorageFileUtil;
import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfigUtil;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

/**
 * 插件配置管理器。
 * 配置管理操作由PluginRuntime统一串行执行。
 * @author Qinloren
 * @date 2026/12/31 19:19
 */
public final class PluginConfigManager {

    private static final String CONFIG_FILE = "config.yml";
    private static final int MAX_CONFIG_BYTES = 512 * 1024;

    private final PluginManifestReader reader;

    /**
     * 创建插件配置管理器。
     *
     * @param reader 插件配置读取器
     */
    public PluginConfigManager(PluginManifestReader reader) {
        this.reader = Objects.requireNonNull(reader);
    }

    /**
     * 初始化并读取插件配置。
     *
     * @param directory 插件数据目录
     * @param defaults 默认配置
     * @return 配置快照
     */
    public PluginConfigSnapshot initialize(Path directory, Map<String, Object> defaults) {
        Path file = resolveFile(directory);
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) {
            return replace(directory, defaults, Map.of());
        }
        return read(directory, defaults);
    }

    /**
     * 读取插件配置。
     * @param directory 插件数据目录
     * @param defaults 默认配置
     * @return 配置快照
     */
    public PluginConfigSnapshot read(Path directory, Map<String, Object> defaults) {
        Path file = resolveFile(directory);
        try {
            return PluginConfigSnapshot.of(defaults, reader.readConfig(file));
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_READ_FAILED, e);
        } catch (IllegalArgumentException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PLUGIN_CONFIG, e);
        }
    }

    /**
     * 局部更新用户配置。
     * @param directory 插件数据目录
     * @param defaults 默认配置
     * @param changes 待更新配置
     * @return 更新后的配置快照
     */
    public PluginConfigSnapshot update(Path directory, Map<String, Object> defaults, Map<String, Object> changes) {
        PluginConfigSnapshot current = read(directory, defaults);
        Map<String, Object> merged;
        try {
            merged = PluginConfigUtil.merge(current.customConfig(), changes);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PLUGIN_CONFIG, e);
        }
        return replace(directory, defaults, merged);
    }

    /**
     * 整体替换用户配置。
     * @param directory 插件数据目录
     * @param defaults 默认配置
     * @param custom 新用户配置
     * @return 更新后的配置快照
     */
    public PluginConfigSnapshot replace(Path directory, Map<String, Object> defaults, Map<String, Object> custom) {
        Path file = resolveFile(directory);
        PluginConfigSnapshot snapshot;
        try {
            snapshot = PluginConfigSnapshot.of(defaults, custom);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PLUGIN_CONFIG, e);
        }
        write(file, snapshot.customConfig());
        return snapshot;
    }

    /**
     * 恢复插件默认配置。
     *
     * @param directory 插件数据目录
     * @param defaults 默认配置
     * @return 重置后的配置快照
     */
    public PluginConfigSnapshot reset(Path directory, Map<String, Object> defaults) {
        return replace(directory, defaults, Map.of());
    }

    /**
     * 更新插件运行时配置快照。
     *
     * @param config 当前运行时配置对象
     * @param snapshot 新配置快照
     * @return 生效配置是否发生变化
     */
    public boolean apply(DefaultPluginConfig config, PluginConfigSnapshot snapshot) {
        Map<String, Object> next = snapshot.effectiveConfig();
        if (config.getValues().equals(next)) {
            return false;
        }
        config.replace(next);
        return true;
    }

    private static Path resolveFile(Path directory) {
        return Objects.requireNonNull(directory).resolve(CONFIG_FILE);
    }

    private void write(Path file, Map<String, Object> custom) {
        validateTarget(file);
        byte[] data = serialize(custom);
        try {
            validateSerialized(data, custom);
            StorageFileUtil.writeAtomically(file, data);
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_WRITE_FAILED, e);
        } finally {
            Arrays.fill(data, (byte) 0);
        }
    }

    private static void validateTarget(Path file) {
        if (!Files.notExists(file, LinkOption.NOFOLLOW_LINKS) && !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_FILE_INVALID);
        }
    }

    private static byte[] serialize(Map<String, Object> config) {
        try {
            DumperOptions options = new DumperOptions();
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
            options.setDefaultScalarStyle(DumperOptions.ScalarStyle.PLAIN);
            options.setIndent(2);
            options.setPrettyFlow(true);
            options.setAllowUnicode(true);
            String content = new Yaml(options).dump(config);
            return content.getBytes(StandardCharsets.UTF_8);
        } catch (YAMLException | IllegalArgumentException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_SERIALIZATION_FAILED, e);
        }
    }

    private void validateSerialized(byte[] data, Map<String, Object> expected) {
        if (data.length > MAX_CONFIG_BYTES) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_SIZE_EXCEEDED);
        }

        Map<String, Object> parsed = reader.readConfig(data);
        if (!expected.equals(parsed)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_ROUND_TRIP_FAILED);
        }
    }
}