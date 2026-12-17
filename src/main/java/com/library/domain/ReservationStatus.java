package com.library.domain;

import java.util.Arrays;
import java.util.List;

public final class ReservationStatus {
    public static final String PENDING = "PENDING";
    public static final String IN_USE = "IN_USE";
    public static final String TEMP_LEAVE = "TEMP_LEAVE";
    public static final String CANCELLED = "CANCELLED";
    public static final String COMPLETED = "COMPLETED";
    public static final String VIOLATED = "VIOLATED";
    public static final List<String> ACTIVE = Arrays.asList(PENDING, IN_USE, TEMP_LEAVE);

    private ReservationStatus() {
    }

    public static boolean isActive(String status) {
        return ACTIVE.contains(status);
    }

    public static String label(String status) {
        if (PENDING.equals(status)) return "待签到";
        if (IN_USE.equals(status)) return "使用中";
        if (TEMP_LEAVE.equals(status)) return "暂离中";
        if (CANCELLED.equals(status)) return "已取消";
        if (COMPLETED.equals(status)) return "已完成";
        if (VIOLATED.equals(status)) return "已违约";
        return status;
    }
}
