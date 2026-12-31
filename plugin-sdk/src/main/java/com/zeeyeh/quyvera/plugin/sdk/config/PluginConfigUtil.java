package com.zeeyeh.quyvera.plugin.sdk.config;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

/**
 * 插件配置数据处理工具.
 * @author Qinloren
 * @date 2026/12/31 19:11
 */
public final class PluginConfigUtil {

    private static final int MAX_DEPTH = 30;
    private static final int MAX_NODES = 50_000;
    private static final int MAX_KEY_LENGTH = 256;
    private static final int MAX_STRING_LENGTH = 64 * 1024;

    private PluginConfigUtil() {
    }

    /**
     * 创建深层不可变配置快照.
     *
     * @param source 原始配置
     * @return 不可变配置
     */
    public static Map<String, Object> freeze(Map<?, ?> source) {
        Objects.requireNonNull(source, "配置不能为空");
        return freezeMap(source, 0, new int[1]);
    }

    /**
     * 深度合并默认配置和用户配置.
     * @param defaults 默认配置
     * @param custom 用户配置
     * @return 合并后的不可变配置
     */
    public static Map<String, Object> merge(Map<String, Object> defaults, Map<String, Object> custom) {
        Map<String, Object> safeDefaults = freeze(defaults);
        Map<String, Object> safeCustom = freeze(custom);
        return freeze(mergeMaps(safeDefaults, safeCustom));
    }

    /**
     * 根据路径获取配置项.
     * @param values 配置快照
     * @param path 配置路径
     * @return 配置值，不存在时返回null
     */
    public static Object resolve(Map<String, Object> values, String path) {
        Objects.requireNonNull(path, "配置路径不能为空");
        if (path.isBlank()) {
            throw new IllegalArgumentException("配置路径不能为空");
        }
        // 优先匹配完整键，兼容旧版配置读取行为。
        if (values.containsKey(path)) {
            return values.get(path);
        }
        String[] segments = path.split("\\.", -1);
        Object current = values;
        for (String segment : segments) {
            if (segment.isBlank()) {
                throw new IllegalArgumentException("配置路径不合法");
            }
            if (!(current instanceof Map<?, ?> mapping)) {
                return null;
            }
            current = mapping.get(segment);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private static Map<String, Object> freezeMap(Map<?, ?> source, int depth, int[] nodes) {
        checkLimits(depth, nodes);
        Map<String, Object> result = new LinkedHashMap<>();
        for (var entry : source.entrySet()) {
            if (!(entry.getKey() instanceof String key) || key.isBlank() || key.length() > MAX_KEY_LENGTH) {
                throw new IllegalArgumentException("配置键必须为非空字符串");
            }
            result.put(key, freezeValue(entry.getValue(), depth + 1, nodes));
        }
        return Collections.unmodifiableMap(result);
    }

    private static Object freezeValue(Object value, int depth, int[] nodes) {
        if (value instanceof Map<?, ?> mapping) {
            return freezeMap(mapping, depth, nodes);
        }
        checkLimits(depth, nodes);
        if (value instanceof List<?> list) {
            List<Object> result = new ArrayList<>();
            for (Object item : list) {
                result.add(freezeValue(item, depth + 1, nodes));
            }
            return Collections.unmodifiableList(result);
        }
        if (value instanceof String text && text.length() > MAX_STRING_LENGTH) {
            throw new IllegalArgumentException("配置字符串长度超过限制");
        }
        if (isScalar(value)) {
            return value;
        }
        throw new IllegalArgumentException("不支持的配置数据类型");
    }

    private static boolean isScalar(Object value) {
        if (value instanceof Double number) {
            return Double.isFinite(number);
        }
        if (value instanceof Float number) {
            return Float.isFinite(number);
        }
        return value instanceof String || value instanceof Boolean || value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long || value instanceof BigInteger || value instanceof BigDecimal;
    }

    private static void checkLimits(int depth, int[] nodes) {
        if (depth > MAX_DEPTH) {
            throw new IllegalArgumentException("配置嵌套深度超过限制");
        }
        if (++nodes[0] > MAX_NODES) {
            throw new IllegalArgumentException("配置节点数量超过限制");
        }
    }

    private static Map<String, Object> mergeMaps(Map<?, ?> defaults, Map<?, ?> custom) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (var entry : defaults.entrySet()) {
            result.put((String) entry.getKey(), entry.getValue());
        }
        for (var entry : custom.entrySet()) {
            String key = (String) entry.getKey();
            Object previous = result.get(key);
            Object current = entry.getValue();
            if (previous instanceof Map<?, ?> previousMap && current instanceof Map<?, ?> currentMap) {
                result.put(key, mergeMaps(previousMap, currentMap));
            } else {
                result.put(key, current);
            }
        }
        return result;
    }
}