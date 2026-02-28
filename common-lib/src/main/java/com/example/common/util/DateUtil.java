package com.example.common.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @deprecated Use java.time API instead.
 */
@Deprecated
public class DateUtil {
    public static String format(Date date, String pattern) {
        if (date == null) return null;
        return new SimpleDateFormat(pattern).format(date);
    }
}
