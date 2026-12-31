package com.zeeyeh.quyvera.plugin.runtime.loader;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 插件API导入管理器.
 * @author Qinloren
 * @date 2026/12/31 22:38
 */
public final class PluginApiImports {

    private final List<PluginApiExport> imports;

    /**
     * 创建API导入管理器.
     *
     * @param imports 直接依赖插件的API导出列表
     */
    public PluginApiImports(List<PluginApiExport> imports) {
        this.imports = List.copyOf(imports);
        validateConflicts();
    }

    /**
     * 创建空API导入管理器.
     *
     * @return 空导入管理器
     */
    public static PluginApiImports empty() {
        return new PluginApiImports(List.of());
    }

    /**
     * 查找指定API类的提供者.
     *
     * @param className 类全限定名
     * @return API提供者
     */
    public Optional<PluginApiExport> findProvider(String className) {
        Objects.requireNonNull(className);
        return imports.stream()
                .filter(item -> item.matches(className))
                .findFirst();
    }

    /**
     * 判断指定类型是否由直接依赖插件导出.
     *
     * @param type API类型
     * @return 是否为合法导入类型
     */
    public boolean containsType(Class<?> type) {
        return findProvider(type.getName())
                .map(provider -> provider.classLoader() == type.getClassLoader())
                .orElse(false);
    }

    /**
     * 校验本插件导出包与依赖导入包是否冲突.
     * @param exports 本插件导出包
     */
    public void validateOwnExports(List<String> exports) {
        for (String ownPackage : exports) {
            for (PluginApiExport imported : imports) {
                for (String importedPackage : imported.packages()) {
                    if (overlaps(ownPackage, importedPackage)) {
                        throw new IllegalArgumentException("自身导出包与依赖API冲突: " + ownPackage);
                    }
                }
            }
        }
    }

    private void validateConflicts() {
        for (int i = 0; i < imports.size(); i++) {
            for (int j = i + 1; j < imports.size(); j++) {
                validateConflict(imports.get(i), imports.get(j));
            }
        }
    }

    private void validateConflict(PluginApiExport first, PluginApiExport second) {
        for (String left : first.packages()) {
            for (String right : second.packages()) {
                if (overlaps(left, right)) {
                    throw new IllegalArgumentException("插件API导出包冲突: " + first.pluginId() + " / " + second.pluginId() + " / " + left + " / " + right);
                }
            }
        }
    }

    private static boolean overlaps(String first, String second) {
        return first.equals(second) || first.startsWith(second + ".") || second.startsWith(first + ".");
    }
}