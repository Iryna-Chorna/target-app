package com.example.app.e2e;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Reads E2E settings from local.properties on the test classpath. */
public final class TestConfig {

    private static final String FILE = "local.properties";
    private static final Properties PROPS = load();

    private TestConfig() {
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " not found on the test classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + FILE, e);
        }
        return props;
    }

    public static String appUrl() {
        String value = PROPS.getProperty("app.url");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Property 'app.url' is missing in " + FILE);
        }
        return value.trim();
    }

    public static String browser() {
        return PROPS.getProperty("browser", "chrome");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(PROPS.getProperty("browser.headless", "true"));
    }
}
