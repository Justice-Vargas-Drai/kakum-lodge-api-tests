package com.kakum.lodge.api.models;

import java.math.BigDecimal;

/** The body sent to create or change a cabin. */
public record CabinRequest(String name, int sleeps, BigDecimal nightlyRate) {
}
