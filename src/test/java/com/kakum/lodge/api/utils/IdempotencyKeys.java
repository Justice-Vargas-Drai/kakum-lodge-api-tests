package com.kakum.lodge.api.utils;

import java.util.UUID;

/** Makes keys no other test, or earlier run, has used. */
public final class IdempotencyKeys {

    public static final String HEADER = "Idempotency-Key";
    public static final String REPLAYED_HEADER = "Idempotent-Replayed";

    private IdempotencyKeys() { }

    public static String unique() {
        return UUID.randomUUID().toString();
    }

    /** A unique key padded to an exact length, or a normal one when no length is given. */
    public static String unique(Integer length) {
        String key = unique();
        return length == null ? key : key + "x".repeat(length - key.length());
    }
}
