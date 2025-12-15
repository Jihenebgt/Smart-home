package com.example.smarthome.util;

import java.time.LocalTime;

public final class TimeUtils {
    private TimeUtils() {}

    public static boolean isNight() {
        LocalTime now = LocalTime.now();
        return now.isAfter(LocalTime.of(22, 0)) || now.isBefore(LocalTime.of(6, 0));
    }
}
