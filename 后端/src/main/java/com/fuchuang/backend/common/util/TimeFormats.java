package com.fuchuang.backend.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class TimeFormats {

    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TimeFormats() {
    }

    public static String formatDisplay(LocalDateTime value) {
        return value == null ? null : value.format(DISPLAY_FORMATTER);
    }
}
