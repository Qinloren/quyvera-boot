package com.zeeyeh.quyvera.model.domain.ref;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.google.common.base.Preconditions;

/**
 * 板块标识
 */
public interface PlateRef {

    record ByPlateId(Long plateId) implements PlateRef {
        public ByPlateId {
            Preconditions.checkNotNull(plateId, "板块Id不能为空");
            Preconditions.checkArgument(plateId > 0, "板块Id必须大于0");
        }

        @Override
        public String toString() {
            return "ByPlateId[%s]".formatted(plateId);
        }
    }

    record ByPlateSlug(String slug) implements PlateRef {
        public ByPlateSlug {
            Preconditions.checkNotNull(slug, "URL路径别名不能为空");
        }

        @Override
        public String toString() {
            return "ByPlateSlug[%s]".formatted(slug);
        }
    }

    record ByPlateName(String name) implements PlateRef {
        public ByPlateName {
            Preconditions.checkNotNull(name, "板块名称不能为空");
        }

        @Override
        public String toString() {
            return "ByPlateName[%s]".formatted(name);
        }
    }

    static PlateRef ofPlateId(Long plateId) {
        return new ByPlateId(plateId);
    }

    static PlateRef ofPlateSlug(String slug) {
        return new ByPlateSlug(slug);
    }

    static PlateRef ofPlateName(String name) {
        return new ByPlateName(name);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    static PlateRef parse(String raw) {
        Preconditions.checkArgument(StrUtil.isNotBlank(raw), "板块标识不能为空");
        String text = StrUtil.trimToEmpty(raw);
        Preconditions.checkArgument(text.length() <= 254, "板块标识长度超出限制");
        if (StrUtil.startWith(text, "slug:")) {
            return ofPlateSlug(StrUtil.subAfter(text, "slug:", true));
        }
        if (text.matches("[0-9]+")) {
            return ofPlateId(Long.parseLong(text));
        }
        return ofPlateName(text);
    }

    default String value() {
        return switch (this) {
            case ByPlateId p -> p.plateId().toString();
            case ByPlateSlug p -> p.slug();
            case ByPlateName p -> p.name();
            default -> throw new IllegalArgumentException("不支持的板块标识");
        };
    }
}
