package com.kakum.lodge.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Reads the suite's settings. A -D option on the command line wins over the properties file. */
public final class ApiConfig {

    private static final String CONFIG_FILE = "/config/dev.properties";
    private static final String BASE_URI = "api.baseUri";
    private static final Properties SETTINGS = load();

    private ApiConfig() { }

    public static String baseUri() {
        return System.getProperty(BASE_URI, SETTINGS.getProperty(BASE_URI));
    }

    private static Properties load() {
        try (InputStream file = ApiConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (file == null) {
                throw new IllegalStateException("Missing config file: " + CONFIG_FILE);
            }
            Properties settings = new Properties();
            settings.load(file);
            return settings;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + CONFIG_FILE, e);
        }
    }
}
