package samacourant;

import java.util.List;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Onglet 1 : gestion des appareils + estimation de la consommation. */
public class AppareilsView extends BorderPane {

    private final Dao dao;
    private final ConsommationService service;
    private final Runnable onChange;

    private final TableView<Appareil> table = new TableView<>();
    private final TextField tfNom = Main.champ("Ex : Climatiseur");
    private final TextField tfPuissance = Main.champ("Puissance en W");
    private final TextField tfHeures = Main.champ("0 à 24");
    private final TextField tfJours = Main.champ("1 à 31");
    private final ComboBox<String> cbPiece = new ComboBox<>(
            FXCollections.observableArrayList("Salon", "Cuisine", "Chambre", "Bureau", "Autre"));
    private final Label lblTotal = new Label();
    private final ListView<String> lvTop = new ListView<>();
    private double totalKwh;
    private double totalCout;

    @SuppressWarnings("unchecked")
    public AppareilsView(Dao dao, ConsommationService service, Runnable onChange) {
        this.dao = dao;
        this.service = service;
        this.onChange = onChange;
        setPadding(new Insets(15));
        setStyle("-fx-background-color:white;");

        cbPiece.setValue("Salon");
        cbPiece.setStyle("-fx-border-color:" + Main.BLEU_BORDURE + ";-fx-border-radius:4;-fx-background-radius:4;");

        // --- Formulaire ---
        GridPane grille = new GridPane();
        grille.setHgap(12);
        grille.setVgap(10);
        grille.addRow(0, Main.etiquette("Nom"), tfNom, Main.etiquette("Puissance (W)"), tfPuissance,
                Main.etiquette("Pièce"), cbPiece);
        grille.addRow(1, Main.etiquette("Heures / jour"), tfHeures, Main.etiquette("Jours / mois"), tfJours);

        Button btAjouter = Main.bouton("Ajouter", true);
        Button btModifier = Main.bouton("Modifier", true);
        Button btSupprimer = Main.bouton("Supprimer", false);
        Button btVider = Main.bouton("Vider le formulaire", false);
        btAjouter.setOnAction(e -> Main.executer(this::ajouter));
        btModifier.setOnAction(e -> Main.executer(this::modifier));
        btSupprimer.setOnAction(e -> Main.executer(this::supprimer));
        btVider.setOnAction(e -> viderFormulaire());
        HBox boutons = new HBox(10, btAjouter, btModifier, btSupprimer, btVider);

        VBox formulaire = Main.carte("Mes appareils", grille, boutons);

        // --- Tableau ---
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        Main.styleTable(table);
        table.getColumns().addAll(
                col("Appareil", Appareil::getNom, false),
                col("Pièce", Appareil::getPiece, false),
                col("Puissance (W)", a -> Main.fmt(a.getPuissanceW()), true),
                col("Heures/jour", a -> Main.fmt1(a.getHeuresJour()), true),
                col("Jours/mois", a -> String.valueOf(a.getJoursMois()), true),
                col("kWh/mois", a -> Main.fmt1(service.kwh(a)), true),
                col("Coût (FCFA)", a -> Main.fmt(service.coutAppareil(a, totalKwh, totalCout)), true));
        table.getSelectionModel().selectedItemProperty().addListener((o, ancien, a) -> {
            if (a != null) {
                tfNom.setText(a.getNom());
                tfPuissance.setText(String.valueOf(a.getPuissanceW()));
                tfHeures.setText(String.valueOf(a.getHeuresJour()));
                tfJours.setText(String.valueOf(a.getJoursMois()));
                cbPiece.setValue(a.getPiece());
            }
        });

        // --- Résumé ---
        lblTotal.setWrapText(true);
        lblTotal.setStyle("-fx-font-size:15px;-fx-text-fill:" + Main.ORANGE_FONCE + ";-fx-font-weight:bold;");
        lvTop.setStyle("-fx-selection-bar:#BBDEFB;");
        lvTop.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle(empty ? "" : "-fx-text-fill:" + Main.ORANGE_FONCE + ";-fx-font-weight:bold;");
            }
        });
        lvTop.setPrefHeight(230);
        VBox resume = Main.carte("Estimation mensuelle", lblTotal, Main.etiquette("Les plus gros consommateurs"), lvTop);
        resume.setPrefWidth(300);

        setTop(formulaire);
        setCenter(table);
        setRight(resume);
        BorderPane.setMargin(table, new Insets(12, 12, 0, 0));
        BorderPane.setMargin(resume, new Insets(12, 0, 0, 0));
    }

    private TableColumn<Appareil, String> col(String titre, Function<Appareil, String> f, boolean orange) {
        TableColumn<Appareil, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        if (orange) {
            c.setCellFactory(tc -> new TableCell<Appareil, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                    setStyle(empty ? "" : "-fx-text-fill:" + Main.ORANGE_FONCE + ";-fx-font-weight:bold;");
                }
            });
        }
        return c;
    }

    private Appareil lireFormulaire(int id) {
        String nom = tfNom.getText().trim();
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'appareil est obligatoire.");
        }
        double w = Main.nombre(tfPuissance.getText(), "La puissance");
        double h = Main.nombre(tfHeures.getText(), "Les heures par jour");
        double j = Main.nombre(tfJours.getText(), "Les jours par mois");
        if (w <= 0) {
            throw new IllegalArgumentException("La puissance doit être supérieure à 0.");
        }
        if (h <= 0 || h > 24) {
            throw new IllegalArgumentException("Les heures par jour doivent être comprises entre 0 (exclu) et 24.");
        }
        if (j < 1 || j > 31 || j != Math.floor(j)) {
            throw new IllegalArgumentException("Les jours par mois doivent être un entier entre 1 et 31.");
        }
        String piece = cbPiece.getValue() == null ? "Autre" : cbPiece.getValue();
        return new Appareil(id, nom, w, h, (int) j, piece);
    }

    private void ajouter() {
        dao.ajouterAppareil(lireFormulaire(0));
        viderFormulaire();
        onChange.run();
    }

    private void modifier() {
        Appareil sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            throw new IllegalArgumentException("Sélectionnez d'abord un appareil dans le tableau.");
        }
        dao.modifierAppareil(lireFormulaire(sel.getId()));
        onChange.run();
    }

    private void supprimer() {
        Appareil sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            throw new IllegalArgumentException("Sélectionnez d'abord un appareil dans le tableau.");
        }
        if (Main.confirmer("Supprimer l'appareil « " + sel.getNom() + " » ?")) {
            dao.supprimerAppareil(sel.getId());
            viderFormulaire();
            onChange.run();
        }
    }

    private void viderFormulaire() {
        tfNom.clear();
        tfPuissance.clear();
        tfHeures.clear();
        tfJours.clear();
        cbPiece.setValue("Salon");
        table.getSelectionModel().clearSelection();
    }

    public void rafraichir() {
        List<Appareil> donnees = dao.listerAppareils();
        totalKwh = service.kwhTotal(donnees);
        totalCout = service.cout(totalKwh);
        table.setItems(FXCollections.observableArrayList(donnees));
        table.refresh();
        lblTotal.setText("Total : " + Main.fmt1(totalKwh) + " kWh\nFacture estimée : " + Main.fmt(totalCout) + " FCFA");

        List<Appareil> classement = service.classement(donnees);
        lvTop.getItems().clear();
        for (int i = 0; i < Math.min(5, classement.size()); i++) {
            Appareil a = classement.get(i);
            double part = totalKwh > 0 ? service.kwh(a) / totalKwh * 100 : 0;
            lvTop.getItems().add((i + 1) + ".  " + a.getNom() + " : " + Main.fmt1(service.kwh(a))
                    + " kWh (" + Main.fmt1(part) + " %)");
        }
    }
}
