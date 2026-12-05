package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Vérifie la connexion à la base et affiche les tables trouvées. */
public class Main {

    public static void main(String[] args) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            DatabaseMetaData meta = cnx.getMetaData();
            System.out.println("Connecté à " + meta.getDatabaseProductName()
                    + " " + meta.getDatabaseProductVersion());
            System.out.println("URL : " + DatabaseConnection.getUrl());

            System.out.println("Tables :");
            try (ResultSet tables = meta.getTables(cnx.getCatalog(), cnx.getSchema(), "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    System.out.println("  - " + tables.getString("TABLE_NAME"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Connexion impossible à " + DatabaseConnection.getUrl());
            System.err.println("Cause : " + e.getMessage());
            System.err.println("Vérifiez que la base est démarrée et que db.properties est correct.");
        }
    }
}
