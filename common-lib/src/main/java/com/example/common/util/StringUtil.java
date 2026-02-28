package com.example.common.util;

/**
 * @deprecated Use org.springframework.util.StringUtils instead.
 */
@Deprecated
public class StringUtil {
    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isNotEmpty(String s) {
        return !isEmpty(s);
    }

    public static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
