package com.urlshortener.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private final Properties properties;
    
    public AppConfig() {
        this.properties = loadProperties();
    }
    
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                props.setProperty("app.base-url", "clck.ru");
                props.setProperty("app.default-ttl-hours", "24");
                props.setProperty("app.default-click-limit", "100");
                props.setProperty("app.cleanup-interval-minutes", "60");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
        return props;
    }
    
    public String getBaseUrl() {
        return properties.getProperty("app.base-url");
    }
    
    public int getDefaultTtlHours() {
        return Integer.parseInt(properties.getProperty("app.default-ttl-hours"));
    }
    
    public int getDefaultClickLimit() {
        return Integer.parseInt(properties.getProperty("app.default-click-limit"));
    }
    
    public int getCleanupIntervalMinutes() {
        return Integer.parseInt(properties.getProperty("app.cleanup-interval-minutes"));
    }
}