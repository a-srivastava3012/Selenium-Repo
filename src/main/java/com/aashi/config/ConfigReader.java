package com.aashi.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static Properties properties = new Properties();

    static {
        String env = System.getProperty("env", "test");
        String configFilePath = "src/test/resources/config/" + env + ".properties";

        log.info("Loading config for environment: {}", env);

        try (FileInputStream fis = new FileInputStream(configFilePath)) {
            properties.load(fis);
            log.info("Config loaded from: {}", configFilePath);
        } catch (IOException e) {
            log.error("Cannot load config file: {}. Error: {}", configFilePath, e.getMessage());
            throw new RuntimeException("Config file not found: " + configFilePath, e);
        }
    }


    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isEmpty()) {
            throw new RuntimeException("Property '" + key + "' not found in config file.");
        }
        return value.trim();
    }

    public static String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }
}
