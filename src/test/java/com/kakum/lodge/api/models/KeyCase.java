package com.kakum.lodge.api.models;

import com.kakum.lodge.api.utils.IdempotencyKeys;

import java.util.Map;

/** One unusable Idempotency-Key: a fixed value, a length to generate, or neither when no header is sent. */
public record KeyCase(String scenario, String key, Integer keyLength) {

    public Map<String, String> toHeaders() {
        if (keyLength != null) {
            return Map.of(IdempotencyKeys.HEADER, IdempotencyKeys.unique(keyLength));
        }
        return key == null ? Map.of() : Map.of(IdempotencyKeys.HEADER, key);
    }

    @Override
    public String toString() {
        return scenario;
    }
}
