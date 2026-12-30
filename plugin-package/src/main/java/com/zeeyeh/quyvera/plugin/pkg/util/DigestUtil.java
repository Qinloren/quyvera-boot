package com.zeeyeh.quyvera.plugin.pkg.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/12/30 15:02
 */
public final class DigestUtil {

    private static final String ALGORITHM = "SHA-256";

    private static final int HEX_LENGTH = 64;

    private DigestUtil() {
    }

    /**
     * 计算SHA-256摘要。
     *
     * @param data 原始数据
     * @return 摘要字节数组
     */
    public static byte[] sha256(byte[] data) {
        Objects.requireNonNull(data, "摘要数据不能为空");
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            return digest.digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前JVM不支持指定的摘要算法", e);
        }
    }

    /**
     * 计算十六进制SHA-256摘要。
     *
     * @param data 原始数据
     * @return 十六进制摘要字符串
     */
    public static String sha256Hex(byte[] data) {
        return HexFormat.of().formatHex(sha256(data));
    }

    /**
     * 校验SHA-256摘要。
     *
     * @param data 原始数据
     * @param expectedDigest 预期摘要
     * @return 摘要是否匹配
     */
    public static boolean verifySha256(byte[] data, String expectedDigest) {
        if (expectedDigest == null || expectedDigest.length() != HEX_LENGTH) {
            return false;
        }
        try {
            byte[] expected = HexFormat.of().parseHex(expectedDigest);
            byte[] actual = sha256(data);
            return MessageDigest.isEqual(actual, expected);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}