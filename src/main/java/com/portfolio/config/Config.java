package com.portfolio.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads settings. A -Dname=value on the command line wins over config.properties. */
public final class Config {
    private static final Properties FILE = load();

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key, FILE.getProperty(key));
        if (value == null) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }
        return value.trim();
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found");
            }
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
    }
}
