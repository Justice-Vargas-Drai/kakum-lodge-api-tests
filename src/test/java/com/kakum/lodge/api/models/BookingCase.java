package com.kakum.lodge.api.models;

/** One row of booking test data. Rows only fill in the columns their test needs. */
public record BookingCase(String scenario, BookingData booking, Integer keyLength, String message, String field) {

    @Override
    public String toString() {
        return scenario;
    }
}
