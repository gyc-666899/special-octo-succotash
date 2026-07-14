package com.counselor.util;

public class LoginUser {
    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE_HOLDER = new ThreadLocal<>();

    public static void set(Long userId, String role) {
        HOLDER.set(userId);
        ROLE_HOLDER.set(role);
    }

    public static Long id() {
        return HOLDER.get();
    }

    public static String role() {
        return ROLE_HOLDER.get();
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(ROLE_HOLDER.get());
    }

    public static void clear() {
        HOLDER.remove();
        ROLE_HOLDER.remove();
    }
}
