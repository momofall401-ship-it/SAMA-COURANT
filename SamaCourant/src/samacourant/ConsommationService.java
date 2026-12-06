package samacourant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Calculs : kWh, coût par tranches, classement et scénarios avant/après. */
public class ConsommationService {

    private final Dao dao;
    private List<double[]> tarifs;

    public ConsommationService(Dao dao) {
        this.dao = dao;
        this.tarifs = dao.listerTarifs();
    }

    public double kwh(double puissanceW, double heuresJour, int joursMois) {
        return puissanceW * heuresJour * joursMois / 1000.0;
    }

    public double kwh(Appareil a) {
        return kwh(a.getPuissanceW(), a.getHeuresJour(), a.getJoursMois());
    }

    public double kwhTotal(List<Appareil> appareils) {
        double total = 0;
        for (Appareil a : appareils) {
            total += kwh(a);
        }
        return total;
    }

    /** Coût (FCFA) d'une consommation mensuelle selon les tranches de la base. */
    public double cout(double kwh) {
        double total = 0;
        for (double[] t : tarifs) {
            if (kwh > t[0]) {
                total += (Math.min(kwh, t[1]) - t[0]) * t[2];
            }
        }
        return total;
    }

    /** Part du coût total attribuée à un appareil (proportionnelle à ses kWh). */
    public double coutAppareil(Appareil a, double kwhTotal, double coutTotal) {
        return kwhTotal <= 0 ? 0 : coutTotal * kwh(a) / kwhTotal;
    }

    public List<Appareil> classement(List<Appareil> appareils) {
        List<Appareil> copie = new ArrayList<>(appareils);
        copie.sort(Comparator.comparingDouble((Appareil a) -> kwh(a)).reversed());
        return copie;
    }

    /**
     * Simule de nouvelles habitudes pour un appareil.
     * Retourne {kWh avant, kWh après, coût avant, coût après, économie en %}.
     */
    public double[] scenario(List<Appareil> appareils, Appareil cible, double nouvellesHeures, int nouveauxJours) {
        double avant = kwhTotal(appareils);
        double apres = avant - kwh(cible) + kwh(cible.getPuissanceW(), nouvellesHeures, nouveauxJours);
        double coutAvant = cout(avant);
        double coutApres = cout(apres);
        double pct = coutAvant > 0 ? (coutAvant - coutApres) / coutAvant * 100.0 : 0;
        return new double[] {avant, apres, coutAvant, coutApres, pct};
    }
}
