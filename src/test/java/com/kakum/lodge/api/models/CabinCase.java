package com.kakum.lodge.api.models;

/** One row of cabin test data; the scenario becomes the test's name in the report. */
public record CabinCase(String scenario, CabinRequest request, String field) {

    @Override
    public String toString() {
        return scenario;
    }
}
