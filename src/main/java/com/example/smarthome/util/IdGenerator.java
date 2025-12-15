package com.example.smarthome.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {
    private static final AtomicInteger seq = new AtomicInteger(1000);

    private IdGenerator() {}

    public static String nextId() {
        return "dev-" + seq.getAndIncrement();
    }
}
