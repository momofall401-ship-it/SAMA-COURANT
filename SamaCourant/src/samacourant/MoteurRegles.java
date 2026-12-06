package samacourant;

import java.util.ArrayList;
import java.util.List;

/** Moteur de règles : alertes de seuil et recommandations. */
public class MoteurRegles {

    private final ConsommationService service;

    public MoteurRegles(ConsommationService service) {
        this.service = service;
    }

    public boolean depasse(double kwh, double cout, double seuil, String unite) {
        return "kWh".equals(unite) ? kwh > seuil : cout > seuil;
    }

    public List<String> recommandations(List<Appareil> appareils, double seuil, String unite) {
        List<String> r = new ArrayList<>();
        if (appareils.isEmpty()) {
            r.add("Ajoutez vos appareils pour obtenir des conseils personnalisés.");
            return r;
        }
        double kwhTotal = service.kwhTotal(appareils);
        double coutTotal = service.cout(kwhTotal);

        // Règle 1 : dépassement du seuil -> 3 appareils à cibler
        if (depasse(kwhTotal, coutTotal, seuil, unite)) {
            r.add("ATTENTION : la consommation estimée dépasse votre seuil de " + Main.fmt(seuil) + " " + unite
                    + ". Ciblez en priorité ces 3 appareils :");
            List<Appareil> top = service.classement(appareils);
            for (int i = 0; i < Math.min(3, top.size()); i++) {
                Appareil a = top.get(i);
                r.add("     Cible " + (i + 1) + " : " + a.getNom() + " - " + Main.fmt1(service.kwh(a))
                        + " kWh/mois (environ " + Main.fmt(service.coutAppareil(a, kwhTotal, coutTotal)) + " FCFA)");
            }
        }

        // Règle 2 : un appareil pèse plus de 40 % de la facture
        for (Appareil a : appareils) {
            double part = kwhTotal > 0 ? service.kwh(a) / kwhTotal * 100.0 : 0;
            if (part > 40) {
                r.add("Conseil : « " + a.getNom() + " » représente " + Main.fmt1(part)
                        + " % de votre facture (environ " + Main.fmt(service.coutAppareil(a, kwhTotal, coutTotal))
                        + " FCFA). Réduisez son usage ou testez un scénario.");
            }
        }

        // Règle 3 : climatisation au-delà de 8 h par jour
        for (Appareil a : appareils) {
            if (a.getNom().toLowerCase().contains("clim") && a.getHeuresJour() > 8) {
                double[] s = service.scenario(appareils, a, a.getHeuresJour() - 2, a.getJoursMois());
                r.add("Conseil : « " + a.getNom() + " » tourne " + Main.fmt1(a.getHeuresJour())
                        + " h par jour (plus de 8 h). Réglez-le sur 26 °C et coupez 2 h par jour : économie d'environ "
                        + Main.fmt(s[2] - s[3]) + " FCFA par mois.");
            }
        }

        // Règle 4 : éclairage non LED
        for (Appareil a : appareils) {
            String n = a.getNom().toLowerCase();
            if ((n.contains("ampoule") || n.contains("lampe")) && !n.contains("led") && a.getPuissanceW() > 40) {
                r.add("Conseil : remplacez « " + a.getNom() + " » par des ampoules LED (jusqu'à 80 % d'économie).");
            }
        }

        if (r.isEmpty()) {
            r.add("Bravo : aucune anomalie détectée. Votre consommation est maîtrisée.");
        }
        return r;
    }
}
