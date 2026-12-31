package com.zeeyeh.quyvera.plugin.runtime.metadata;

import com.zeeyeh.quyvera.plugin.pkg.constant.QypConstants;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeErrorCode;
import com.zeeyeh.quyvera.plugin.runtime.exception.PluginRuntimeException;
import com.zeeyeh.quyvera.plugin.sdk.api.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.config.PluginConfigUtil;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarFile;

/**
 * 仅解析安全的YAML数据类型；不会根据YAML标签实例化任意Java类.
 * @author Qinloren
 * @date 2026/12/30 13:13
 */
public final class PluginManifestReader {
    public static final String MANIFEST_PATH = QypConstants.PLUGIN_MANIFEST_FILE;
    private static final int MAX_BYTES = 512 * 1024;

    public PluginManifest read(Path jarPath) throws IOException {
        try (JarFile jar = new JarFile(jarPath.toFile())) {
            var jvmManifest = jar.getManifest();
            if (jvmManifest != null && jvmManifest.getMainAttributes().getValue("Class-Path") != null) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.JAR_CLASS_PATH_UNSUPPORTED);
            }
            var entry = jar.getJarEntry(MANIFEST_PATH);
            if (entry == null || entry.isDirectory()) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_MANIFEST_MISSING);
            }
            try (InputStream input = jar.getInputStream(entry)) {
                return read(input);
            }
        }
    }

    /**
     * 从输入流读取插件描述信息。
     *
     * @param input 插件描述文件输入流
     * @return 插件描述信息
     * @throws IOException 插件描述文件读取失败
     */
    public PluginManifest read(InputStream input) throws IOException {
        if (input == null) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_MANIFEST_MISSING);
        }
        try {
            Map<String, Object> map = readYaml(input);
            return parse(map);
        } catch (YAMLException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_MANIFEST_YAML_INVALID, e);
        } catch (IllegalArgumentException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PLUGIN_MANIFEST, e);
        }
    }

    private static PluginManifest parse(Map<String, Object> map) {
        if (!Integer.valueOf(1).equals(map.get("schema-version"))) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_MANIFEST_SCHEMA_UNSUPPORTED);
        }
        var pluginMeta = new PluginMeta(text(map, "id"), text(map, "name"), text(map, "version"),
            optionalText(map, "description"), text(map, "api-version"), text(map, "main-class"),
            readAuthors(map.get("authors")));
        List<String> providers = new ArrayList<>();
        for (Object value : sequence(map.get("patch-providers"))) {
            if (!(value instanceof String s) || s.isBlank()) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PATCH_PROVIDER_DECLARATION);
            }
            providers.add(s.trim());
        }
        Map<String, String> deps = new LinkedHashMap<>();
        for (Object value : sequence(map.get("dependencies"))) {
            Map<String, Object> dep = mapping(value);
            String id = text(dep, "id");
            String version = text(dep, "version");
            if (deps.putIfAbsent(id, version) != null) {
                throw new PluginRuntimeException(PluginRuntimeErrorCode.DUPLICATE_PLUGIN_DEPENDENCY, "重复插件依赖: " + id);
            }
        }
        return new PluginManifest(pluginMeta, providers, deps, mapping(map.getOrDefault("config", Map.of())), readExports(map.get("exports")));
    }

    public Map<String, Object> readConfig(Path file) throws IOException {
        if (Files.notExists(file, LinkOption.NOFOLLOW_LINKS)) {
            return Map.of();
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_FILE_INVALID);
        }
        try (InputStream input = Files.newInputStream(file)) {
            return readYaml(input);
        } catch (YAMLException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_YAML_INVALID, e);
        } catch (IllegalArgumentException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PLUGIN_CONFIG, e);
        }
    }


    /**
     * 从字节数组解析插件配置。
     * @param data YAML配置数据
     * @return 配置映射
     */
    public Map<String, Object> readConfig(byte[] data) {
        Objects.requireNonNull(data, "配置数据不能为空");
        try (InputStream input = new ByteArrayInputStream(data)) {
            return readYaml(input);
        } catch (YAMLException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_YAML_INVALID, e);
        } catch (IllegalArgumentException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.INVALID_PLUGIN_CONFIG, e);
        } catch (IOException e) {
            throw new PluginRuntimeException(PluginRuntimeErrorCode.PLUGIN_CONFIG_READ_FAILED, e);
        }
    }


    private static Map<String, Object> readYaml(InputStream in) throws IOException {
        byte[] data = in.readNBytes(MAX_BYTES + 1);
        if (data.length > MAX_BYTES) {
            throw new IllegalArgumentException("YAML文件超过大小限制");
        }
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setMaxAliasesForCollections(0);
        options.setNestingDepthLimit(30);
        options.setCodePointLimit(MAX_BYTES);
        Object value = new Yaml(new SafeConstructor(options)).load(new String(data, StandardCharsets.UTF_8));
        return mapping(value == null ? Map.of() : value);
    }


    /**
     * 读取插件API导出声明.
     * @param value YAML导出包声明
     * @return 导出包列表
     */
    private static List<String> readExports(Object value) {
        List<String> exports = new ArrayList<>();
        for (Object item : sequence(value)) {
            if (!(item instanceof String name) || name.isBlank()) {
                throw new IllegalArgumentException("非法插件API导出声明");
            }
            exports.add(name);
        }
        return List.copyOf(exports);
    }


    private static Map<String, Object> mapping(Object object) {
        if (!(object instanceof Map<?, ?> source)) {
            throw new IllegalArgumentException("YAML需要映射对象");
        }
        return PluginConfigUtil.freeze(source);
    }

    private static Object freeze(Object value) {
        if (value instanceof Map<?, ?>) {
            return mapping(value);
        }
        if (value instanceof List<?> list) {
            return list.stream().map(PluginManifestReader::freeze).toList();
        }
        if (value instanceof String || value instanceof Boolean || value instanceof Number) {
            return value;
        }
        throw new IllegalArgumentException("只支持字符串、布尔值、数字、列表、映射；不支持null或自定义YAML类型");
    }

    private static List<?> sequence(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof List<?> list) {
            return list;
        }
        throw new IllegalArgumentException("YAML需要列表");
    }

    private static String text(Map<String, Object> map, String key) {
        if (!(map.get(key) instanceof String s) || s.isBlank()) {
            throw new IllegalArgumentException("字段必须是非空字符串: " + key);
        }
        return s.trim();
    }

    private static String[] readAuthors(Object value) {
        if (value == null) {
            return new String[0];
        }
        List<?> authors = value instanceof String ? List.of(value) : sequence(value);
        List<String> names = new ArrayList<>();
        for (Object author : authors) {
            if (!(author instanceof String name) || name.isBlank()) {
                throw new IllegalArgumentException("作者必须为非空字符串");
            }
            names.add(name.trim());
        }
        return names.toArray(String[]::new);
    }

    private static String optionalText(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return "";
        }
        if (!(v instanceof String s)) {
            throw new IllegalArgumentException("字段必须是字符串: " + key);
        }
        return s;
    }
}
