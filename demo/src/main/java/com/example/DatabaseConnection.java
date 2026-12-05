package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties projectEnv = readProjectEnv();
        String database = value("POSTGRES_DB", projectEnv, "Bibliotheque");
        String host = value("POSTGRES_HOST", projectEnv, "localhost");
        String port = value("POSTGRES_PORT", projectEnv, "5432");
        String url = environmentValue("DB_URL");
        String user = environmentValue("DB_USER");
        String password = environmentValue("DB_PASSWORD");

        if (url == null) {
            url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        }
        if (user == null) {
            user = value("POSTGRES_USER", projectEnv, "bibliotheque");
        }
        if (password == null) {
            password = environmentValue("POSTGRES_PASSWORD");
        }
        if (password == null) {
            password = projectEnv.getProperty("POSTGRES_PASSWORD");
        }

        if (password == null || password.isBlank()) {
            throw new SQLException(
                "Configuration PostgreSQL manquante. Définissez DB_URL, DB_USER et DB_PASSWORD, "
                    + "ou configurez POSTGRES_* dans le fichier .env du projet."
            );
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String environmentValue(String name) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? null : value;
    }

    private static String value(String name, Properties properties, String defaultValue) {
        String environmentValue = environmentValue(name);
        if (environmentValue != null) {
            return environmentValue;
        }
        String value = properties.getProperty(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static Properties readProjectEnv() throws SQLException {
        Path directory = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (directory != null) {
            Path envFile = directory.resolve(".env");
            if (Files.isRegularFile(envFile)) {
                return readEnvFile(envFile);
            }
            directory = directory.getParent();
        }
        return new Properties();
    }

    private static Properties readEnvFile(Path envFile) throws SQLException {
        Properties properties = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(envFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String entry = line.trim();
                if (entry.isEmpty() || entry.startsWith("#")) {
                    continue;
                }

                int separator = entry.indexOf('=');
                if (separator <= 0) {
                    throw new SQLException("Entrée invalide dans le fichier .env.");
                }

                String name = entry.substring(0, separator).trim();
                String value = entry.substring(separator + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                properties.setProperty(name, value);
            }
        } catch (IOException e) {
            throw new SQLException("Impossible de lire le fichier .env du projet.", e);
        }
        return properties;
    }
}
