package com.zeeyeh.quyvera.model.domain;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.google.common.base.Preconditions;

import java.util.regex.Pattern;

/**
 * 用户标识
 */
public interface UserRef {

    Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    record ByUserId (Long userId) implements UserRef {
        public ByUserId {
            Preconditions.checkNotNull(userId, "用户Id不能为空");
            Preconditions.checkArgument(userId > 0, "用户Id必须为正数");
        }

        @Override
        public String toString() {
            return "ByUserId[%s]".formatted(userId);
        }
    }

    record ByUsername (String username) implements UserRef {
        public ByUsername {
            Preconditions.checkArgument(StrUtil.isNotBlank(username), "用户名不能为空");
        }

        @Override
        public String toString() {
            return "ByUsername[%s]".formatted(username);
        }
    }

    record ByEmail (String email) implements UserRef {
        public ByEmail {
            Preconditions.checkArgument(StrUtil.isNotBlank(email), "邮箱地址不能为空");
        }

        @Override
        public String toString() {
            return "ByEmail[%s]".formatted(email);
        }
    }

    record ByPhone (String phone) implements UserRef {
        public ByPhone {
            Preconditions.checkNotNull(phone, "");
            Preconditions.checkArgument(StrUtil.isNotBlank(phone), "手机号不能为空");
        }

        @Override
        public String toString() {
            return "ByPhone[%s]".formatted(phone);
        }
    }

    static UserRef ofUserId(Long userId) {
        return new ByUserId(userId);
    }

    static UserRef ofUsername(String username) {
        return new ByUsername(username);
    }

    static UserRef ofEmail(String email) {
        return new ByEmail(email);
    }

    static UserRef ofPhone(String phone) {
        return new ByPhone(phone);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    static UserRef parse(String raw) {
        Preconditions.checkArgument(StrUtil.isNotBlank(raw), "用户标识不能为空");
        String text = StrUtil.trimToEmpty(raw);
        Preconditions.checkArgument(text.length() <= 254, "用户标识长度超出限制");
        if (text.contains("@")) {
            return ofEmail(text);
        }
        if (PHONE_PATTERN.matcher(text).matches()) {
            return ofPhone(text);
        }
        if (text.matches("[0-9]+")) {
            return ofUserId(Long.parseLong(text));
        }
        return ofUsername(text);
    }

    default String value() {
        return switch (this) {
            case ByUserId u -> u.userId().toString();
            case ByUsername u -> u.username();
            case ByEmail u -> u.email();
            case ByPhone u -> u.phone();
            default -> throw new IllegalArgumentException("不支持的用户标识");
        };
    }
}
