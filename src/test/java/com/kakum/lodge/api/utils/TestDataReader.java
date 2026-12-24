package com.kakum.lodge.api.utils;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Stream;

/** Loads test data from the JSON files in src/test/resources/testdata. */
public final class TestDataReader {

    private static final String ROOT = "/testdata/";
    private static final ObjectMapper JSON = new ObjectMapper();

    private TestDataReader() { }

    /** Reads a file that holds one JSON object. */
    public static <T> T readOne(String file, Class<T> type) {
        return read(file, JSON.constructType(type));
    }

    /** Reads a file that holds a JSON array, one element per test case. */
    public static <T> Stream<T> readCases(String file, Class<T> type) {
        List<T> cases = read(file, JSON.getTypeFactory().constructCollectionType(List.class, type));
        return cases.stream();
    }

    private static <T> T read(String file, JavaType type) {
        try (InputStream data = TestDataReader.class.getResourceAsStream(ROOT + file)) {
            if (data == null) {
                throw new IllegalArgumentException("Missing test data file: " + ROOT + file);
            }
            return JSON.readValue(data, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read test data file: " + ROOT + file, e);
        }
    }
}
