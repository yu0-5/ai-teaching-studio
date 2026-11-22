package com.fuchuang.backend.common.util;

public final class FileLabelUtils {

    private FileLabelUtils() {
    }

    public static String formatFileSize(long size) {
        if (size >= 1024L * 1024L) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
        if (size >= 1024L) {
            return Math.round(size / 1024.0) + " KB";
        }
        return size + " B";
    }
}
