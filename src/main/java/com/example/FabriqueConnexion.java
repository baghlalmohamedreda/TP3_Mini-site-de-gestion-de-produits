
package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class FabriqueConnexion {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = FabriqueConnexion.class
                .getResourceAsStream("/db.properties")) {

            if (in == null) {
                throw new IOException("Fichier db.properties introuvable");
            }

            CONFIG.load(in);

            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.username"),
                CONFIG.getProperty("db.password")
        );
    }
}
