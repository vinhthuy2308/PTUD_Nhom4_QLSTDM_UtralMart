package Util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {
    private static final String SPECIAL = "!@#$%&*+-_";

    private PasswordUtil() { }

    /** Mật khẩu khởi tạo dùng tên đăng nhập theo mẫu <tên đăng nhập>@123. */
    public static String taoMatKhau(String tenDangNhap) {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được rỗng.");
        }
        return tenDangNhap.trim() + "@123";
    }

    public static boolean hopLe(String password) {
        if (password == null || password.length() <= 6) return false;
        boolean uppercase = false, digit = false, special = false;
        for (char ch : password.toCharArray()) {
            uppercase |= Character.isUpperCase(ch);
            digit |= Character.isDigit(ch);
            special |= SPECIAL.indexOf(ch) >= 0;
        }
        return uppercase && digit && special;
    }

    public static String sha256(String rawPassword) {
        if (rawPassword == null) throw new IllegalArgumentException("Mật khẩu không được null.");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(64);
            for (byte value : digest) result.append(String.format("%02x", value & 0xff));
            return result.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("JRE không hỗ trợ SHA-256.", ex);
        }
    }
    public static boolean khop(String rawPassword, String expectedHash) {
        if (expectedHash == null) return false;
        return MessageDigest.isEqual(sha256(rawPassword).getBytes(StandardCharsets.UTF_8), expectedHash.getBytes(StandardCharsets.UTF_8));
    }
}

