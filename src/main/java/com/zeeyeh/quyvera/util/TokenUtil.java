package com.zeeyeh.quyvera.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;

/**
 * Token工具类
 * @author Qinloren
 * @date 2026/12/21 16:17
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TokenUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 生产随机访问令牌
     * @return 访问令牌
     */
    public static String generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.encodeWithoutPadding(bytes);
    }

    /**
     * 将 token 转换为 hash标识
     * @param token token字符串
     * @return hash标识
     */
    public static String hash(String token) {
        return DigestUtil.sha256Hex(token);
    }
}
