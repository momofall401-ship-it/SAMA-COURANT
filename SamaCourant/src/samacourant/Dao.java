package samacourant;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Accès aux données : toutes les opérations CRUD (requêtes préparées). */
public class Dao {

    private final DatabaseManager db;

    public Dao(DatabaseManager db) {
        this.db = db;
    }

    private RuntimeException erreur(SQLException e) {
        return new RuntimeException("Erreur base de données : " + e.getMessage(), e);
    }

    // ---------------- Appareils ----------------

    public List<Appareil> listerAppareils() {
        List<Appareil> liste = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM appareil ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Appareil(rs.getInt("id"), rs.getString("nom"), rs.getDouble("puissance_w"),
                        rs.getDouble("heures_jour"), rs.getInt("jours_mois"), rs.getString("piece")));
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
        return liste;
    }

    public void ajouterAppareil(Appareil a) {
        String sql = "INSERT INTO appareil (nom, puissance_w, heures_jour, jours_mois, piece) VALUES (?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNom());
            ps.setDouble(2, a.getPuissanceW());
            ps.setDouble(3, a.getHeuresJour());
            ps.setInt(4, a.getJoursMois());
            ps.setString(5, a.getPiece());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    public void modifierAppareil(Appareil a) {
        String sql = "UPDATE appareil SET nom=?, puissance_w=?, heures_jour=?, jours_mois=?, piece=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNom());
            ps.setDouble(2, a.getPuissanceW());
            ps.setDouble(3, a.getHeuresJour());
            ps.setInt(4, a.getJoursMois());
            ps.setString(5, a.getPiece());
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    public void supprimerAppareil(int id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM appareil WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    // ---------------- Relevés ----------------

    public List<Releve> listerReleves() {
        List<Releve> liste = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM releve ORDER BY annee, mois");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Releve(rs.getInt("id"), rs.getInt("mois"), rs.getInt("annee"),
                        rs.getDouble("kwh"), rs.getDouble("montant")));
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
        return liste;
    }

    /** Ajoute un relevé ; s'il existe déjà un relevé pour ce mois, il est remplacé. */
    public void enregistrerReleve(Releve r) {
        try (Connection c = db.getConnection()) {
            try (PreparedStatement del = c.prepareStatement("DELETE FROM releve WHERE mois=? AND annee=?")) {
                del.setInt(1, r.getMois());
                del.setInt(2, r.getAnnee());
                del.executeUpdate();
            }
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO releve (mois, annee, kwh, montant) VALUES (?,?,?,?)")) {
                ins.setInt(1, r.getMois());
                ins.setInt(2, r.getAnnee());
                ins.setDouble(3, r.getKwh());
                ins.setDouble(4, r.getMontant());
                ins.executeUpdate();
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    public void supprimerReleve(int id) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM releve WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    // ---------------- Tarifs ----------------

    /** Retourne les tranches sous la forme {min, max, prix par kWh}. */
    public List<double[]> listerTarifs() {
        List<double[]> liste = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM tarif ORDER BY tranche_min");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new double[] {rs.getDouble("tranche_min"), rs.getDouble("tranche_max"),
                    rs.getDouble("prix_kwh")});
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
        return liste;
    }

    // ---------------- Paramètres ----------------

    public String getParametre(String cle, String defaut) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT valeur FROM parametre WHERE cle=?")) {
            ps.setString(1, cle);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : defaut;
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    public void setParametre(String cle, String valeur) {
        String sql = "INSERT INTO parametre (cle, valeur) VALUES (?,?) ON DUPLICATE KEY UPDATE valeur=VALUES(valeur)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cle);
            ps.setString(2, valeur);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    // ---------------- Utilisateurs ----------------

    public boolean emailExiste(String email) {
        String emailNorm = normaliserEmail(email);
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM utilisateur WHERE email=?")) {
            ps.setString(1, emailNorm);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    /** Crée un nouveau compte utilisateur avec mot de passe haché (SHA-256 + sel). */
    public Utilisateur inscrireUtilisateur(String nomComplet, String email, String motDePasse) {
        String nom = nomComplet == null ? "" : nomComplet.trim();
        String emailNorm = normaliserEmail(email);
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom complet est obligatoire.");
        }
        if (emailNorm.isEmpty() || !emailNorm.contains("@") || !emailNorm.contains(".")) {
            throw new IllegalArgumentException("Veuillez saisir une adresse e-mail valide.");
        }
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères.");
        }
        if (emailExiste(emailNorm)) {
            throw new IllegalArgumentException("Un compte existe déjà avec cet e-mail.");
        }

        String hash = hacherMotDePasse(motDePasse);
        String sql = "INSERT INTO utilisateur (nom_complet, email, mot_de_passe) VALUES (?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.setString(2, emailNorm);
            ps.setString(3, hash);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                return new Utilisateur(id, nom, emailNorm);
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    /** Vérifie les identifiants et retourne l'utilisateur connecté, ou lève une erreur explicite. */
    public Utilisateur connecterUtilisateur(String email, String motDePasse) {
        String emailNorm = normaliserEmail(email);
        if (emailNorm.isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            throw new IllegalArgumentException("Veuillez renseigner votre e-mail et votre mot de passe.");
        }
        String sql = "SELECT id, nom_complet, email, mot_de_passe FROM utilisateur WHERE email=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, emailNorm);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !verifierMotDePasse(motDePasse, rs.getString("mot_de_passe"))) {
                    throw new IllegalArgumentException("E-mail ou mot de passe incorrect.");
                }
                return new Utilisateur(rs.getInt("id"), rs.getString("nom_complet"), rs.getString("email"));
            }
        } catch (SQLException e) {
            throw erreur(e);
        }
    }

    private static String normaliserEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String hacherMotDePasse(String motDePasse) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        byte[] hash = sha256(sel, motDePasse);
        return versHex(sel) + ":" + versHex(hash);
    }

    private static boolean verifierMotDePasse(String motDePasse, String stocke) {
        if (stocke == null) {
            return false;
        }
        String[] parts = stocke.split(":");
        if (parts.length != 2) {
            return false;
        }
        try {
            byte[] sel = depuisHex(parts[0]);
            byte[] attendu = depuisHex(parts[1]);
            byte[] calcule = sha256(sel, motDePasse);
            return MessageDigest.isEqual(attendu, calcule);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] sha256(byte[] sel, String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(sel);
            return md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String versHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] depuisHex(String hex) {
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            out[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return out;
    }
}
