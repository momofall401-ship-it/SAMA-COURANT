package samacourant;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Connexion JDBC à MySQL (WampServer), création automatique de la base,
 * des tables et des données de démonstration au premier lancement.
 */
public class DatabaseManager {

    private static final String SERVEUR = "jdbc:mysql://localhost:3306/";
    private static final String BASE = "economie_electricite";
    private static final String PARAMS =
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(SERVEUR + BASE + PARAMS, UTILISATEUR, MOT_DE_PASSE);
    }

    public void initialiser() throws SQLException {
        try (Connection c = DriverManager.getConnection(SERVEUR + PARAMS, UTILISATEUR, MOT_DE_PASSE);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + BASE
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
        }
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS appareil ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(100) NOT NULL, "
                    + "puissance_w DOUBLE NOT NULL, heures_jour DOUBLE NOT NULL, "
                    + "jours_mois INT NOT NULL, piece VARCHAR(50) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS releve ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, mois INT NOT NULL, annee INT NOT NULL, "
                    + "kwh DOUBLE NOT NULL, montant DOUBLE NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tarif ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, tranche_min DOUBLE NOT NULL, "
                    + "tranche_max DOUBLE NOT NULL, prix_kwh DOUBLE NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS parametre ("
                    + "cle VARCHAR(50) PRIMARY KEY, valeur VARCHAR(100) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS utilisateur ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "nom_complet VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(120) NOT NULL UNIQUE, "
                    + "mot_de_passe VARCHAR(255) NOT NULL, "
                    + "date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            donneesDemo(c);
        }
    }

    private boolean vide(Connection c, String table) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    private void donneesDemo(Connection c) throws SQLException {
        if (vide(c, "appareil")) {
            Object[][] appareils = {
                {"Réfrigérateur", 150, 10, 30, "Cuisine"},
                {"Climatiseur", 1200, 9, 30, "Chambre"},
                {"Téléviseur", 100, 5, 30, "Salon"},
                {"Ventilateur", 60, 10, 30, "Chambre"},
                {"Ampoules (x8)", 72, 5, 30, "Salon"},
                {"Fer à repasser", 1000, 1, 12, "Chambre"},
                {"Machine à laver", 500, 1, 12, "Cuisine"},
                {"Ordinateur portable", 65, 6, 30, "Bureau"},
                {"Pompe à eau", 750, 2, 30, "Autre"}};
            String sql = "INSERT INTO appareil (nom, puissance_w, heures_jour, jours_mois, piece) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Object[] a : appareils) {
                    ps.setString(1, (String) a[0]);
                    ps.setDouble(2, ((Number) a[1]).doubleValue());
                    ps.setDouble(3, ((Number) a[2]).doubleValue());
                    ps.setInt(4, ((Number) a[3]).intValue());
                    ps.setString(5, (String) a[4]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
        if (vide(c, "tarif")) {
            // Tarifs indicatifs (modifiables dans phpMyAdmin)
            double[][] tarifs = {{0, 150, 90}, {150, 250, 110}, {250, 999999, 136}};
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO tarif (tranche_min, tranche_max, prix_kwh) VALUES (?,?,?)")) {
                for (double[] t : tarifs) {
                    ps.setDouble(1, t[0]);
                    ps.setDouble(2, t[1]);
                    ps.setDouble(3, t[2]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
        if (vide(c, "releve")) {
            double[][] releves = {{7, 2026, 380, 42180}, {8, 2026, 410, 46260}, {9, 2026, 395, 44220},
                {10, 2026, 430, 48980}, {11, 2026, 445, 51020}, {12, 2026, 420, 47620}};
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO releve (mois, annee, kwh, montant) VALUES (?,?,?,?)")) {
                for (double[] r : releves) {
                    ps.setInt(1, (int) r[0]);
                    ps.setInt(2, (int) r[1]);
                    ps.setDouble(3, r[2]);
                    ps.setDouble(4, r[3]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
        if (vide(c, "parametre")) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("INSERT INTO parametre (cle, valeur) VALUES ('seuil_mensuel','40000')");
                st.executeUpdate("INSERT INTO parametre (cle, valeur) VALUES ('seuil_unite','FCFA')");
            }
        }
    }
}
