package samacourant;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Onglets 2 et 4 : scénarios d'économie, alertes et recommandations. */
public class ScenariosAlertesView {

    private final Dao dao;
    private final ConsommationService service;
    private final MoteurRegles moteur;

    private List<Appareil> donnees;
    private boolean silencieux = false;

    // Scénarios
    private final ComboBox<Appareil> cbAppareil = new ComboBox<>();
    private final Slider slHeures = new Slider(0, 24, 0);
    private final Slider slJours = new Slider(0, 31, 0);
    private final Label lblHeures = new Label();
    private final Label lblJours = new Label();
    private final Label[] kwhL = {new Label("-"), new Label("-"), new Label("-")};
    private final Label[] coutL = {new Label("-"), new Label("-"), new Label("-")};
    private final Label lblEconomie = new Label();

    // Alertes
    private final TextField tfSeuil = Main.champ("Seuil mensuel");
    private final ComboBox<String> cbUnite = new ComboBox<>(FXCollections.observableArrayList("FCFA", "kWh"));
    private final Label lblStatut = new Label();
    private final ListView<String> lvConseils = new ListView<>();

    private final VBox paneScenarios;
    private final VBox paneAlertes;

    public ScenariosAlertesView(Dao dao, ConsommationService service, MoteurRegles moteur) {
        this.dao = dao;
        this.service = service;
        this.moteur = moteur;
        paneScenarios = construireScenarios();
        paneAlertes = construireAlertes();
    }

    public VBox getScenariosPane() {
        return paneScenarios;
    }

    public VBox getAlertesPane() {
        return paneAlertes;
    }

    // ------------------------------------------------------------------
    // Construction : scénarios
    // ------------------------------------------------------------------

    private VBox construireScenarios() {
        cbAppareil.setPrefWidth(340);
        cbAppareil.setStyle("-fx-border-color:" + Main.BLEU_BORDURE + ";-fx-border-radius:4;-fx-background-radius:4;");
        cbAppareil.setConverter(new StringConverter<Appareil>() {
            @Override
            public String toString(Appareil a) {
                return a == null ? "" : a.getNom() + " (" + a.getPiece() + ")";
            }

            @Override
            public Appareil fromString(String s) {
                return null;
            }
        });

        slHeures.setMajorTickUnit(1);
        slHeures.setMinorTickCount(1);
        slHeures.setSnapToTicks(true);
        slHeures.setShowTickMarks(true);
        slJours.setMajorTickUnit(5);
        slJours.setMinorTickCount(4);
        slJours.setSnapToTicks(true);
        slJours.setShowTickMarks(true);
        slHeures.setPrefWidth(420);
        slJours.setPrefWidth(420);
        slHeures.setStyle("-fx-control-inner-background:" + Main.BLEU_CLAIR + ";-fx-accent:" + Main.ORANGE + ";");
        slJours.setStyle("-fx-control-inner-background:" + Main.BLEU_CLAIR + ";-fx-accent:" + Main.ORANGE + ";");

        cbAppareil.valueProperty().addListener((o, a, n) -> {
            if (!silencieux && n != null) {
                silencieux = true;
                slHeures.setValue(n.getHeuresJour());
                slJours.setValue(n.getJoursMois());
                silencieux = false;
                majLabelsSliders();
                simuler();
            }
        });
        slHeures.valueProperty().addListener((o, a, n) -> {
            if (!silencieux) {
                majLabelsSliders();
                simuler();
            }
        });
        slJours.valueProperty().addListener((o, a, n) -> {
            if (!silencieux) {
                majLabelsSliders();
                simuler();
            }
        });

        GridPane reglages = new GridPane();
        reglages.setHgap(14);
        reglages.setVgap(12);
        reglages.addRow(0, Main.etiquette("Appareil"), cbAppareil);
        reglages.addRow(1, Main.etiquette("Heures par jour"), slHeures, lblHeures);
        reglages.addRow(2, Main.etiquette("Jours par mois"), slJours, lblJours);
        lblHeures.setStyle("-fx-font-weight:bold;-fx-text-fill:" + Main.ORANGE_FONCE + ";");
        lblJours.setStyle("-fx-font-weight:bold;-fx-text-fill:" + Main.ORANGE_FONCE + ";");

        GridPane res = new GridPane();
        res.setHgap(30);
        res.setVgap(10);
        res.addRow(0, new Label(""), entete("Avant"), entete("Après"), entete("Écart"));
        res.addRow(1, Main.etiquette("Consommation (kWh/mois)"), kwhL[0], kwhL[1], kwhL[2]);
        res.addRow(2, Main.etiquette("Facture (FCFA/mois)"), coutL[0], coutL[1], coutL[2]);
        for (Label l : kwhL) {
            l.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:" + Main.ORANGE_FONCE + ";");
        }
        for (Label l : coutL) {
            l.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-text-fill:" + Main.ORANGE_FONCE + ";");
        }
        lblEconomie.setWrapText(true);
        lblEconomie.setStyle("-fx-background-color:" + Main.BLEU + ";-fx-text-fill:white;-fx-font-size:15px;"
                + "-fx-font-weight:bold;-fx-padding:12;-fx-background-radius:8;"
                + "-fx-border-color:" + Main.ORANGE + ";-fx-border-width:0 0 0 5;-fx-border-radius:8;");
        lblEconomie.setMaxWidth(Double.MAX_VALUE);

        VBox carte1 = Main.carte("1. Choisissez un appareil et modifiez son usage", reglages);
        VBox carte2 = Main.carte("2. Résultat : avant / après", res, lblEconomie);
        VBox v = new VBox(15, carte1, carte2);
        v.setPadding(new Insets(15));
        v.setStyle("-fx-background-color:white;");
        return v;
    }

    private Label entete(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";-fx-font-size:14px;");
        return l;
    }

    // ------------------------------------------------------------------
    // Construction : alertes
    // ------------------------------------------------------------------

    private VBox construireAlertes() {
        cbUnite.setValue("FCFA");
        cbUnite.setStyle("-fx-border-color:" + Main.BLEU_BORDURE + ";-fx-border-radius:4;-fx-background-radius:4;");
        Button btSeuil = Main.bouton("Enregistrer le seuil", true);
        btSeuil.setOnAction(e -> Main.executer(this::enregistrerSeuil));
        HBox ligne = new HBox(10, Main.etiquette("Seuil mensuel :"), tfSeuil, cbUnite, btSeuil);

        lblStatut.setWrapText(true);
        lblStatut.setMaxWidth(Double.MAX_VALUE);

        lvConseils.setStyle("-fx-selection-bar:#BBDEFB;");
        lvConseils.setCellFactory(lv -> new ListCell<String>() {
            {
                setWrapText(true);
                prefWidthProperty().bind(lv.widthProperty().subtract(30));
            }

            @Override
            protected void updateItem(String s, boolean vide) {
                super.updateItem(s, vide);
                if (vide || s == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(s);
                    boolean alerte = s.startsWith("ATTENTION") || s.trim().startsWith("Cible");
                    setStyle(alerte
                            ? "-fx-text-fill:" + Main.ROUGE + ";-fx-font-weight:bold;-fx-background-color:" + Main.ROUGE_CLAIR + ";"
                            : "-fx-text-fill:" + Main.GRIS + ";");
                }
            }
        });
        VBox.setVgrow(lvConseils, Priority.ALWAYS);

        VBox carteSeuil = Main.carte("Seuil d'alerte", ligne, lblStatut);
        VBox carteConseils = Main.carte("Recommandations", lvConseils);
        VBox.setVgrow(carteConseils, Priority.ALWAYS);
        VBox v = new VBox(15, carteSeuil, carteConseils);
        v.setPadding(new Insets(15));
        v.setStyle("-fx-background-color:white;");
        return v;
    }

    // ------------------------------------------------------------------
    // Logique
    // ------------------------------------------------------------------

    private void majLabelsSliders() {
        lblHeures.setText(Main.fmt1(slHeures.getValue()) + " h");
        lblJours.setText((int) Math.round(slJours.getValue()) + " j");
    }

    private String signe(double v) {
        return (v > 0 ? "+" : "") + Main.fmt1(v);
    }

    private void simuler() {
        Appareil a = cbAppareil.getValue();
        if (a == null || donnees == null) {
            for (int i = 0; i < 3; i++) {
                kwhL[i].setText("-");
                coutL[i].setText("-");
            }
            lblEconomie.setText("Ajoutez d'abord des appareils dans le premier onglet.");
            return;
        }
        int jours = (int) Math.round(slJours.getValue());
        double[] r = service.scenario(donnees, a, slHeures.getValue(), jours);
        kwhL[0].setText(Main.fmt1(r[0]));
        kwhL[1].setText(Main.fmt1(r[1]));
        kwhL[2].setText(signe(r[1] - r[0]));
        coutL[0].setText(Main.fmt(r[2]));
        coutL[1].setText(Main.fmt(r[3]));
        coutL[2].setText(signe(r[3] - r[2]));
        double eco = r[2] - r[3];
        if (eco >= 0) {
            lblEconomie.setStyle("-fx-background-color:" + Main.BLEU + ";-fx-text-fill:white;-fx-font-size:15px;"
                    + "-fx-font-weight:bold;-fx-padding:12;-fx-background-radius:8;"
                    + "-fx-border-color:" + Main.ORANGE + ";-fx-border-width:0 0 0 5;-fx-border-radius:8;");
            lblEconomie.setText("Économie estimée : " + Main.fmt(eco) + " FCFA par mois (" + Main.fmt1(r[4])
                    + " %), soit " + Main.fmt(eco * 12) + " FCFA par an.");
        } else {
            lblEconomie.setStyle("-fx-background-color:" + Main.ROUGE + ";-fx-text-fill:white;-fx-font-size:15px;"
                    + "-fx-font-weight:bold;-fx-padding:12;-fx-background-radius:8;");
            lblEconomie.setText("Surcoût estimé : " + Main.fmt(-eco) + " FCFA par mois (" + Main.fmt1(-r[4])
                    + " % de plus).");
        }
    }

    private void enregistrerSeuil() {
        double seuil = Main.nombre(tfSeuil.getText(), "Le seuil");
        if (seuil <= 0) {
            throw new IllegalArgumentException("Le seuil doit être supérieur à 0.");
        }
        dao.setParametre("seuil_mensuel", String.valueOf(seuil));
        dao.setParametre("seuil_unite", cbUnite.getValue());
        evaluerAlertes();
    }

    private void evaluerAlertes() {
        double seuil = Double.parseDouble(dao.getParametre("seuil_mensuel", "40000"));
        String unite = dao.getParametre("seuil_unite", "FCFA");
        double kwh = service.kwhTotal(donnees);
        double cout = service.cout(kwh);
        String estimation = Main.fmt(cout) + " FCFA (" + Main.fmt1(kwh) + " kWh)";
        if (moteur.depasse(kwh, cout, seuil, unite)) {
            lblStatut.setText("ALERTE : consommation estimée " + estimation + " au-dessus du seuil de "
                    + Main.fmt(seuil) + " " + unite + ".");
            lblStatut.setStyle("-fx-background-color:" + Main.ROUGE + ";-fx-text-fill:white;-fx-font-weight:bold;"
                    + "-fx-padding:12;-fx-background-radius:8;");
        } else {
            lblStatut.setText("Tout va bien : consommation estimée " + estimation + ", sous le seuil de "
                    + Main.fmt(seuil) + " " + unite + ".");
            lblStatut.setStyle("-fx-background-color:#E8F5E9;-fx-text-fill:#1B5E20;-fx-font-weight:bold;"
                    + "-fx-padding:12;-fx-background-radius:8;");
        }
        lvConseils.setItems(FXCollections.observableArrayList(moteur.recommandations(donnees, seuil, unite)));
    }

    public void rafraichir() {
        donnees = dao.listerAppareils();
        Appareil precedent = cbAppareil.getValue();
        int idPrecedent = precedent == null ? -1 : precedent.getId();

        silencieux = true;
        cbAppareil.setItems(FXCollections.observableArrayList(donnees));
        Appareil choix = null;
        for (Appareil a : donnees) {
            if (a.getId() == idPrecedent) {
                choix = a;
            }
        }
        if (choix == null && !donnees.isEmpty()) {
            choix = donnees.get(0);
        }
        cbAppareil.setValue(choix);
        if (choix != null) {
            slHeures.setValue(choix.getHeuresJour());
            slJours.setValue(choix.getJoursMois());
        }
        silencieux = false;

        tfSeuil.setText(dao.getParametre("seuil_mensuel", "40000").replaceAll("\\.0$", ""));
        cbUnite.setValue(dao.getParametre("seuil_unite", "FCFA"));
        majLabelsSliders();
        simuler();
        evaluerAlertes();
    }
}
