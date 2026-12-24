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
        if (length == null) {
            return key;
        }
        if (length < key.length()) {
            throw new IllegalArgumentException(
                    "A unique key needs at least " + key.length() + " characters, but the test data asks for " + length);
        }
        return key + "x".repeat(length - key.length());
    }
}
