package com.zeeyeh.quyvera.model.domain.ref;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.google.common.base.Preconditions;

/**
 * 帖子类型标识
 */
public interface PostTypeRef {

    record ByPostTypeId(Long postTypeId) implements PostTypeRef {
        public ByPostTypeId {
            Preconditions.checkNotNull(postTypeId, "帖子类型Id不能为空");
            Preconditions.checkArgument(postTypeId > 0, "帖子类型Id必须大于0");
        }

        @Override
        public String toString() {
            return "ByPostTypeId[%s]".formatted(postTypeId);
        }
    }

    record ByPostTypeCode(String code) implements PostTypeRef {
        public ByPostTypeCode {
            Preconditions.checkNotNull(code, "帖子类型编码不能为空");
        }

        @Override
        public String toString() {
            return "ByPostTypeCode[%s]".formatted(code);
        }
    }

    static PostTypeRef ofPostTypeId(Long postTypeId) {
        return new ByPostTypeId(postTypeId);
    }

    static PostTypeRef ofPostTypeCode(String code) {
        return new ByPostTypeCode(code);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    static PostTypeRef parse(String raw) {
        Preconditions.checkArgument(StrUtil.isNotBlank(raw), "帖子类型标识不能为空");
        String text = StrUtil.trimToEmpty(raw);
        Preconditions.checkArgument(text.length() <= 254, "帖子类型标识长度不能超过254");
        if (text.matches("[0-9]+")) {
            return ofPostTypeId(Long.parseLong(text));
        }
        return ofPostTypeCode(text);
    }

    default String value() {
        return switch (this) {
            case ByPostTypeId pt -> pt.postTypeId().toString();
            case ByPostTypeCode pt -> pt.code();
            default -> throw new IllegalArgumentException("不支持的帖子类型标识");
        };
    }
}
