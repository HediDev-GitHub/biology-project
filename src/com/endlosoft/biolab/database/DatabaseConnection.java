package com.endlosoft.biolab.database;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Path APP_HOME = resolveAppHome();
    private static final Path CONFIG_PATH = APP_HOME.resolve(Path.of("config", "db.properties"));
    private static final Path EMBEDDED_DB_PATH = APP_HOME.resolve(Path.of("data", "biolab.db"));

    private static boolean embeddedSchemaReady;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (Files.exists(CONFIG_PATH)) {
            return getMySqlConnection();
        }
        return getEmbeddedConnection();
    }

    private static Connection getMySqlConnection() throws SQLException {
        Properties properties = loadProperties();
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password", "");

        if (url == null || user == null) {
            throw new SQLException(
                    "Missing db.url or db.user in config/db.properties. "
                            + "Copy config/db.properties.example to config/db.properties and set your values.");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Connection getEmbeddedConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Embedded database driver (org.sqlite.JDBC) not found on the classpath.", e);
        }

        try {
            Files.createDirectories(EMBEDDED_DB_PATH.getParent());
        } catch (IOException e) {
            throw new SQLException("Could not create data directory: " + EMBEDDED_DB_PATH.getParent(), e);
        }

        Connection connection = DriverManager.getConnection(
                "jdbc:sqlite:" + EMBEDDED_DB_PATH.toAbsolutePath());
        try {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            ensureEmbeddedSchema(connection);
            return connection;
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }

    private static void ensureEmbeddedSchema(Connection connection) throws SQLException {
        synchronized (DatabaseConnection.class) {
            if (embeddedSchemaReady) {
                return;
            }
            try (Statement statement = connection.createStatement()) {
                statement.execute(
                        "CREATE TABLE IF NOT EXISTS patients ("
                                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                + "first_name VARCHAR(50) NOT NULL, "
                                + "last_name VARCHAR(50) NOT NULL, "
                                + "phone VARCHAR(30) NOT NULL, "
                                + "date_of_birth DATE NOT NULL, "
                                + "gender VARCHAR(20) NOT NULL, "
                                + "address VARCHAR(255) NOT NULL)");
                statement.execute(
                        "CREATE TABLE IF NOT EXISTS technicians ("
                                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                + "first_name VARCHAR(50) NOT NULL, "
                                + "last_name VARCHAR(50) NOT NULL, "
                                + "phone VARCHAR(30) NOT NULL, "
                                + "specialization VARCHAR(100) NOT NULL)");
                statement.execute(
                        "CREATE TABLE IF NOT EXISTS measurements ("
                                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                + "patient_id INTEGER NOT NULL, "
                                + "technician_id INTEGER NOT NULL, "
                                + "type VARCHAR(50) NOT NULL, "
                                + "value DECIMAL(10, 2) NOT NULL, "
                                + "unit VARCHAR(30) NOT NULL, "
                                + "measurement_date DATETIME NOT NULL, "
                                + "notes TEXT, "
                                + "FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE, "
                                + "FOREIGN KEY (technician_id) REFERENCES technicians (id))");
            }
            embeddedSchemaReady = true;
        }
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Could not read database configuration: " + CONFIG_PATH, e);
        }
        return properties;
    }

    private static Path resolveAppHome() {
        String property = System.getProperty("biolab.home");
        if (property != null && !property.isBlank()) {
            return Path.of(property).toAbsolutePath();
        }

        try {
            URL location = DatabaseConnection.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation();
            Path path = Path.of(location.toURI());
            if (Files.isRegularFile(path)) {
                Path directory = path.getParent();
                if (directory != null && "app".equals(directory.getFileName().toString())) {
                    Path parent = directory.getParent();
                    if (parent != null
                            && parent.getFileName() != null
                            && "lib".equals(parent.getFileName().toString())
                            && parent.getParent() != null) {
                        return parent.getParent().toAbsolutePath();
                    }
                    if (parent != null && Files.isDirectory(parent.resolve("runtime"))) {
                        return parent.toAbsolutePath();
                    }
                }
                return directory == null
                        ? Path.of("").toAbsolutePath()
                        : directory.toAbsolutePath();
            }

            Path current = path;
            for (int i = 0; i < 8 && current != null; i++) {
                if (Files.isDirectory(current.resolve("src"))
                        || Files.isDirectory(current.resolve("config"))) {
                    return current.toAbsolutePath();
                }
                current = current.getParent();
            }
        } catch (Exception ignored) {
        }

        return Path.of("").toAbsolutePath();
    }
}
