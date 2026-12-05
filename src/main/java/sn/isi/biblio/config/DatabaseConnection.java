package sn.isi.biblio.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Point d'accès unique à la base de données.
 * Les paramètres sont lus une seule fois depuis db.properties (classpath).
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE
                        + " introuvable dans le classpath (copiez db.properties.example dans src/main/resources)");
            }
            PROPS.load(in);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConnection() {
    }

    /** Ouvre une NOUVELLE connexion : l'appelant doit la fermer (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }

    public static String getUrl() {
        return PROPS.getProperty("db.url");
    }
}
