package com.cityinventory.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection manager - maintains a single persistent connection
 */
public class Db {
    private static final Logger logger = LoggerFactory.getLogger(Db.class);
    private static Connection connection;
    private static Properties config;

    static {
        loadConfig();
    }

    private static void loadConfig() {
        config = new Properties();
        try (InputStream input = Db.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (input == null) {
                logger.error("Unable to find app.properties");
                throw new RuntimeException("Configuration file not found");
            }
            config.load(input);
        } catch (IOException e) {
            logger.error("Error loading configuration", e);
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    /**
     * Get the database connection (creates if not exists)
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                String url = config.getProperty("db.url");
                String username = config.getProperty("db.username");
                String password = config.getProperty("db.password");
                String driver = config.getProperty("db.driver");

                Class.forName(driver);
                connection = DriverManager.getConnection(url, username, password);
                logger.info("Database connection established successfully");
            } catch (ClassNotFoundException e) {
                logger.error("MySQL JDBC Driver not found", e);
                throw new SQLException("Database driver not found", e);
            }
        }
        return connection;
    }

    /**
     * Get configuration property
     */
    public static String getProperty(String key) {
        return config.getProperty(key);
    }

    /**
     * Get configuration property as integer
     */
    public static int getIntProperty(String key, int defaultValue) {
        String value = config.getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer value for {}: {}", key, value);
            }
        }
        return defaultValue;
    }

    /**
     * Close the database connection
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }
}
