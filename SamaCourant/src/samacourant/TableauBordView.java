package samacourant;

import java.util.List;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

/** Onglet 3 : tableau de bord (3 graphiques) + saisie des relevés mensuels. */
public class TableauBordView extends BorderPane {

    private static final String[] MOIS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
    private static final String[] PALETTE = {
        "#0D47A1", "#1565C0", "#1E88E5", "#42A5F5", "#90CAF9",
        "#E65100", "#EF6C00", "#FB8C00", "#FFB74D"
    };

    private final Dao dao;
    private final ConsommationService service;

    private final ComboBox<String> cbMois = new ComboBox<>(FXCollections.observableArrayList(MOIS));
    private final TextField tfAnnee = Main.champ("Année");
    private final TextField tfKwh = Main.champ("kWh facturés");
    private final TextField tfMontant = Main.champ("Montant (FCFA)");
    private final TableView<Releve> table = new TableView<>();

    private final BarChart<String, Number> barres = new BarChart<>(new CategoryAxis(), new NumberAxis());
    private final LineChart<String, Number> courbe = new LineChart<>(new CategoryAxis(), new NumberAxis());
    private final PieChart camembert = new PieChart();

    @SuppressWarnings("unchecked")
    public TableauBordView(Dao dao, ConsommationService service) {
        this.dao = dao;
        this.service = service;
        setPadding(new Insets(15));
        setStyle("-fx-background-color:white;");

        // --- Colonne de gauche : saisie + tableau des relevés ---
        cbMois.setPromptText("Mois");
        cbMois.setMaxWidth(Double.MAX_VALUE);
        cbMois.setStyle("-fx-border-color:" + Main.BLEU_BORDURE + ";-fx-border-radius:4;-fx-background-radius:4;");
        tfAnnee.setText("2026");
        Button btEnregistrer = Main.bouton("Enregistrer", true);
        Button btSupprimer = Main.bouton("Supprimer", false);
        btEnregistrer.setOnAction(e -> Main.executer(this::enregistrer));
        btSupprimer.setOnAction(e -> Main.executer(this::supprimer));

        VBox saisie = Main.carte("Relevé mensuel (facture réelle)", cbMois, tfAnnee, tfKwh, tfMontant,
                new HBox(10, btEnregistrer, btSupprimer));

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        Main.styleTable(table);
        table.getColumns().addAll(
                col("Période", Releve::getLibelle, false),
                col("kWh", r -> Main.fmt1(r.getKwh()), true),
                col("Montant (FCFA)", r -> Main.fmt(r.getMontant()), true));
        table.setPrefHeight(260);

        VBox gauche = new VBox(12, saisie, table);
        gauche.setPrefWidth(330);
        gauche.setMinWidth(330);
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

        // --- Graphiques ---
        barres.setTitle("Consommation mensuelle (kWh)");
        barres.setLegendVisible(false);
        barres.setAnimated(false);
        barres.setCategoryGap(20);
        courbe.setTitle("Évolution de la facture (FCFA)");
        courbe.setLegendVisible(false);
        courbe.setAnimated(false);
        camembert.setTitle("Répartition par appareil (kWh/mois)");
        camembert.setLegendVisible(false);
        camembert.setAnimated(false);
        camembert.setStartAngle(90);
        for (Node n : new Node[] {barres, courbe, camembert}) {
            ((javafx.scene.layout.Region) n).setMinSize(0, 0);
        }

        GridPane graphiques = new GridPane();
        graphiques.setHgap(12);
        graphiques.setVgap(12);
        graphiques.setPadding(new Insets(0, 0, 0, 15));
        graphiques.add(barres, 0, 0);
        graphiques.add(courbe, 1, 0);
        graphiques.add(camembert, 0, 1, 2, 1);
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        graphiques.getColumnConstraints().addAll(c, c);
        RowConstraints r = new RowConstraints();
        r.setPercentHeight(50);
        graphiques.getRowConstraints().addAll(r, r);

        setLeft(gauche);
        setCenter(graphiques);
    }

    private TableColumn<Releve, String> col(String titre, java.util.function.Function<Releve, String> f, boolean orange) {
        TableColumn<Releve, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        if (orange) {
            c.setCellFactory(tc -> new TableCell<Releve, String>() {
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

    private void enregistrer() {
        int mois = cbMois.getSelectionModel().getSelectedIndex() + 1;
        if (mois < 1) {
            throw new IllegalArgumentException("Choisissez le mois du relevé.");
        }
        double annee = Main.nombre(tfAnnee.getText(), "L'année");
        double kwh = Main.nombre(tfKwh.getText(), "Les kWh");
        double montant = Main.nombre(tfMontant.getText(), "Le montant");
        if (annee < 2000 || annee > 2100 || annee != Math.floor(annee)) {
            throw new IllegalArgumentException("L'année doit être comprise entre 2000 et 2100.");
        }
        if (kwh <= 0 || montant <= 0) {
            throw new IllegalArgumentException("Les kWh et le montant doivent être supérieurs à 0.");
        }
        dao.enregistrerReleve(new Releve(0, mois, (int) annee, kwh, montant));
        tfKwh.clear();
        tfMontant.clear();
        rafraichir();
    }

    private void supprimer() {
        Releve sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            throw new IllegalArgumentException("Sélectionnez d'abord un relevé dans le tableau.");
        }
        if (Main.confirmer("Supprimer le relevé de " + sel.getLibelle() + " ?")) {
            dao.supprimerReleve(sel.getId());
            rafraichir();
        }
    }

    /** Applique un style CSS à un noeud dès qu'il est créé par le graphique. */
    private static void colorer(ReadOnlyObjectProperty<Node> prop, String style) {
        if (prop.get() != null) {
            prop.get().setStyle(style);
        }
        prop.addListener((o, a, n) -> {
            if (n != null) {
                n.setStyle(style);
            }
        });
    }

    public void rafraichir() {
        List<Releve> releves = dao.listerReleves();
        table.setItems(FXCollections.observableArrayList(releves));

        XYChart.Series<String, Number> serieKwh = new XYChart.Series<>();
        XYChart.Series<String, Number> serieMontant = new XYChart.Series<>();
        colorer(serieMontant.nodeProperty(), "-fx-stroke:" + Main.ROUGE + ";-fx-stroke-width:3px;");
        for (Releve r : releves) {
            XYChart.Data<String, Number> d1 = new XYChart.Data<>(r.getLibelle(), r.getKwh());
            colorer(d1.nodeProperty(), "-fx-bar-fill:" + Main.ORANGE + ";");
            serieKwh.getData().add(d1);
            XYChart.Data<String, Number> d2 = new XYChart.Data<>(r.getLibelle(), r.getMontant());
            colorer(d2.nodeProperty(), "-fx-background-color:" + Main.ROUGE + ",white;-fx-background-insets:0,2;");
            serieMontant.getData().add(d2);
        }
        barres.getData().clear();
        barres.getData().add(serieKwh);
        courbe.getData().clear();
        courbe.getData().add(serieMontant);

        ObservableList<PieChart.Data> parts = FXCollections.observableArrayList();
        int i = 0;
        for (Appareil a : service.classement(dao.listerAppareils())) {
            double kwh = service.kwh(a);
            if (kwh > 0) {
                PieChart.Data d = new PieChart.Data(a.getNom() + " (" + Main.fmt1(kwh) + ")", kwh);
                colorer(d.nodeProperty(), "-fx-pie-color:" + PALETTE[i % PALETTE.length] + ";");
                parts.add(d);
                i++;
            }
        }
        camembert.setData(parts);
    }
}
