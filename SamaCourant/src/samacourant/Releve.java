package samacourant;

/** Modèle d'un relevé mensuel (facture réelle). */
public class Releve {

    public static final String[] MOIS_COURTS = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin",
        "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};

    private int id;
    private int mois;
    private int annee;
    private double kwh;
    private double montant;

    public Releve(int id, int mois, int annee, double kwh, double montant) {
        this.id = id;
        this.mois = mois;
        this.annee = annee;
        this.kwh = kwh;
        this.montant = montant;
    }

    public int getId() { return id; }
    public int getMois() { return mois; }
    public int getAnnee() { return annee; }
    public double getKwh() { return kwh; }
    public double getMontant() { return montant; }

    public String getLibelle() {
        return MOIS_COURTS[mois - 1] + " " + annee;
    }
}
