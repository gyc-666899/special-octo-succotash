package com.counselor.util;

import cn.hutool.crypto.digest.DigestUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class PasswordUtil {
    private static final String BCRYPT_PREFIX = "{bcrypt}";
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(12);

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        return BCRYPT_PREFIX + ENCODER.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith(BCRYPT_PREFIX)) {
            return ENCODER.matches(rawPassword, storedPassword.substring(BCRYPT_PREFIX.length()));
        }
        return DigestUtil.md5Hex(rawPassword).equals(storedPassword);
    }

    public static boolean isLegacyMd5(String storedPassword) {
        return storedPassword != null && storedPassword.matches("^[a-fA-F0-9]{32}$");
    }
}
