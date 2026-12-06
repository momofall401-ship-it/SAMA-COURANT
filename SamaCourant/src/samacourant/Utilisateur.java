package samacourant;

/** Modèle représentant un utilisateur authentifié de SamaCourant. */
public class Utilisateur {

    private final int id;
    private final String nomComplet;
    private final String email;

    public Utilisateur(int id, String nomComplet, String email) {
        this.id = id;
        this.nomComplet = nomComplet;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getEmail() {
        return email;
    }
}
