package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || url.isBlank() || user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new SQLException(
                "Configuration PostgreSQL manquante. Définissez DB_URL, DB_USER et DB_PASSWORD "
                    + "avec les paramètres de PostgreSQL dans Docker."
            );
        }

        return DriverManager.getConnection(url, user, password);
    }
}
