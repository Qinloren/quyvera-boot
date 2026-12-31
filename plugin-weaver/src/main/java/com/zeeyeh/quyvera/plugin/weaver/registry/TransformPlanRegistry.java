package com.zeeyeh.quyvera.plugin.weaver.registry;

import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverErrorCode;
import com.zeeyeh.quyvera.plugin.weaver.exception.WeaverException;

import java.util.*;

/**
 * 一个类转换过程只读取一个不可变规则快照。由 Installer 串行发布.
 * @author Qinloren
 * @date 2026/12/30 13:19
 */
public final class TransformPlanRegistry {
    /**
     * 不可变的转换规则快照
     * @param generation
     * @param all 所有规则
     * @param byClass 按类分组的规则
     */
    public record Snapshot(long generation, List<RegisteredPatch> all,
        Map<String, List<RegisteredPatch>> byClass) {
        public List<RegisteredPatch> forClass(String name) {
            return byClass.getOrDefault(name, List.of());
        }
    }

    private volatile Snapshot snapshot = create(0, List.of());

    public Snapshot snapshot() {
        return snapshot;
    }

    public static Snapshot create(long generation, Collection<RegisteredPatch> rules) {
        Objects.requireNonNull(rules);
        Set<String> ids = new HashSet<>();
        List<RegisteredPatch> sorted = rules.stream().map(Objects::requireNonNull)
            .sorted(Comparator.comparingInt((RegisteredPatch p) -> p.definition().priority())
            .thenComparing(RegisteredPatch::pluginId)
            .thenComparing(p -> p.definition().id())).toList();
        Map<String, List<RegisteredPatch>> index = new HashMap<>();
        for (RegisteredPatch rule : sorted) {
            if (!ids.add(rule.getId())) {
                throw new WeaverException(WeaverErrorCode.DUPLICATE_PATCH, "重复Patch: " + rule.getId());
            }
            index.computeIfAbsent(rule.definition().targetMethod().className(), k -> new ArrayList<>()).add(rule);
        }
        index.replaceAll((k, v) -> List.copyOf(v));
        return new Snapshot(generation, sorted, Map.copyOf(index));
    }

    public synchronized void publish(Snapshot next) {
        if (next.generation() <= snapshot.generation()) {
            throw new IllegalArgumentException("规则版本必须递增");
        }
        snapshot = next;
    }

    public List<RegisteredPatch> getClassPatches(String className) {
        return snapshot.forClass(className);
    }

    public int size() {
        return snapshot.all().size();
    }
}
