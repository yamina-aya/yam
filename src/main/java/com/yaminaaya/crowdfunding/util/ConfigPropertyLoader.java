package com.yaminaaya.crowdfunding.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

public final class ConfigPropertyLoader {
    private static final Logger LOGGER = Logger.getLogger(ConfigPropertyLoader.class.getName());
    private static final Properties PROPERTIES = new Properties();
    private static final String CONFIG_FILE = "config.properties";

    static {
        try (InputStream input = ConfigPropertyLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                PROPERTIES.load(input);
                LOGGER.info("Loaded configuration from " + CONFIG_FILE);
            } else {
                LOGGER.warning("Configuration file " + CONFIG_FILE + " not found on classpath.");
            }
        } catch (IOException ex) {
            LOGGER.severe("Failed to load configuration file: " + ex.getMessage());
        }
    }

    private ConfigPropertyLoader() {
    }

    public static String getProperty(String key) {
        return PROPERTIES.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return PROPERTIES.getProperty(key, defaultValue);
    }
}
