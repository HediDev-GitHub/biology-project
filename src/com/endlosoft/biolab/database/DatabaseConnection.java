package com.endlosoft.biolab.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Path CONFIG_PATH = Path.of("config", "db.properties");

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = loadProperties();
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password", "");

        if (url == null || user == null) {
            throw new SQLException(
                    "Missing db.url or db.user in config/db.properties. "
                            + "Copy config/db.properties.example to config/db.properties and set your values.");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() throws SQLException {
        if (!Files.exists(CONFIG_PATH)) {
            throw new SQLException(
                    "Database configuration not found: config/db.properties. "
                            + "Copy config/db.properties.example to config/db.properties and set your local values.");
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Could not read database configuration: " + CONFIG_PATH, e);
        }
        return properties;
    }
}
