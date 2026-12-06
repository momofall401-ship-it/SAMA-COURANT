package samacourant;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * SamaCourant - Optimisation de la consommation d'électricité.
 * Point d'entrée JavaFX + utilitaires de style (thème bleu, orange et blanc ; alertes en rouge).
 */
public class Main extends Application {

    public static final String BLEU = "#1565C0";
    public static final String BLEU_FONCE = "#0D47A1";
    public static final String BLEU_CLAIR = "#E3F2FD";
    public static final String BLEU_BORDURE = "#90CAF9";
    public static final String ORANGE = "#EF6C00";
    public static final String ORANGE_FONCE = "#E65100";
    public static final String ORANGE_CLAIR = "#FFF3E0";
    public static final String ROUGE = "#C62828";
    public static final String ROUGE_FONCE = "#8E0000";
    public static final String ROUGE_CLAIR = "#FDECEA";
    public static final String GRIS = "#4A4A4A";

    private AppareilsView appareilsView;
    private ScenariosAlertesView scenariosView;
    private TableauBordView tableauBordView;
    private BorderPane racine;
    private BorderPane espacePrincipal;
    private final List<Button> boutonsMenu = new ArrayList<>();
    private Button boutonMenuActif;
    private AccueilView accueilView;
    private AuthView authView;
    private HBox zoneUtilisateur;
    private Label lblUtilisateur;

    @Override
    public void start(Stage stage) {
        DatabaseManager db = new DatabaseManager();
        try {
            db.initialiser();
        } catch (Exception e) {
            erreur("Connexion à MySQL impossible.\n\nVérifiez que WampServer est démarré "
                    + "(icône verte) puis relancez l'application.\n\nDétail : " + e.getMessage());
            Platform.exit();
            return;
        }

        Dao dao = new Dao(db);
        ConsommationService service = new ConsommationService(dao);
        MoteurRegles moteur = new MoteurRegles(service);

        appareilsView = new AppareilsView(dao, service, this::toutRafraichir);
        scenariosView = new ScenariosAlertesView(dao, service, moteur);
        tableauBordView = new TableauBordView(dao, service);

        espacePrincipal = construireMenuVertical();

        Label titre = new Label("SamaCourant");
        titre.setStyle("-fx-font-size:26px;-fx-font-weight:bold;-fx-text-fill:white;");
        Label sousTitre = new Label("Maîtrisez votre consommation d'électricité");
        sousTitre.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#FFCC80;");
        VBox textes = new VBox(2, titre, sousTitre);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        lblUtilisateur = new Label();
        lblUtilisateur.setStyle("-fx-text-fill:#FFE0B2;-fx-font-weight:bold;-fx-font-size:13px;");
        Button btnDeconnexion = new Button("Déconnexion");
        String styleDeco = "-fx-background-color:" + ORANGE + ";-fx-text-fill:white;"
                + "-fx-font-weight:bold;-fx-background-radius:6;-fx-padding:6 14 6 14;-fx-cursor:hand;";
        String styleDecoSurvol = "-fx-background-color:" + ORANGE_FONCE + ";-fx-text-fill:white;"
                + "-fx-font-weight:bold;-fx-background-radius:6;-fx-padding:6 14 6 14;-fx-cursor:hand;";
        btnDeconnexion.setStyle(styleDeco);
        btnDeconnexion.setOnMouseEntered(e -> btnDeconnexion.setStyle(styleDecoSurvol));
        btnDeconnexion.setOnMouseExited(e -> btnDeconnexion.setStyle(styleDeco));
        btnDeconnexion.setOnAction(e -> seDeconnecter());

        zoneUtilisateur = new HBox(12, lblUtilisateur, btnDeconnexion);
        zoneUtilisateur.setAlignment(Pos.CENTER_RIGHT);
        zoneUtilisateur.setVisible(false);
        zoneUtilisateur.setManaged(false);

        HBox entete = new HBox(16, textes, espace, zoneUtilisateur);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setPadding(new Insets(14, 22, 14, 22));
        entete.setStyle("-fx-background-color:linear-gradient(to right," + BLEU_FONCE + "," + BLEU + ");"
                + "-fx-border-color:transparent transparent " + ORANGE + " transparent;-fx-border-width:0 0 4 0;");

        racine = new BorderPane();
        racine.setTop(entete);
        racine.setStyle("-fx-background-color:white;");

        authView = new AuthView(dao, this::ouvrirMenuPrincipal, () -> racine.setCenter(accueilView));
        accueilView = new AccueilView(
                () -> {
                    authView.afficherModeConnexion(false);
                    racine.setCenter(authView);
                },
                () -> {
                    authView.afficherModeInscription();
                    racine.setCenter(authView);
                });

        racine.setCenter(accueilView);

        stage.setTitle("SamaCourant - Économie d'électricité");
        try (InputStream iconeStream = Main.class.getResourceAsStream("/samacourant/icone.png")) {
            if (iconeStream != null) {
                stage.getIcons().add(new Image(iconeStream));
            }
        } catch (IOException ignored) {
        }
        stage.setScene(new Scene(racine, 1220, 760));
        stage.setMinWidth(1020);
        stage.setMinHeight(640);
        stage.show();
    }

    private void ouvrirMenuPrincipal(Utilisateur utilisateur) {
        lblUtilisateur.setText("Connecté : " + utilisateur.getNomComplet());
        zoneUtilisateur.setVisible(true);
        zoneUtilisateur.setManaged(true);
        toutRafraichir();
        if (!boutonsMenu.isEmpty()) {
            selectionnerMenu(boutonsMenu.get(0), appareilsView);
        }
        racine.setCenter(espacePrincipal);
    }

    private void seDeconnecter() {
        if (confirmer("Voulez-vous vraiment vous déconnecter ?")) {
            zoneUtilisateur.setVisible(false);
            zoneUtilisateur.setManaged(false);
            lblUtilisateur.setText("");
            authView.reinitialiserChamps();
            racine.setCenter(accueilView);
        }
    }

    private void toutRafraichir() {
        executer(() -> {
            appareilsView.rafraichir();
            scenariosView.rafraichir();
            tableauBordView.rafraichir();
        });
    }

    private BorderPane construireMenuVertical() {
        VBox barre = new VBox(10);
        barre.setPrefWidth(225);
        barre.setMinWidth(225);
        barre.setPadding(new Insets(18, 12, 18, 12));
        barre.setStyle("-fx-background-color:#F0F6FF;-fx-border-color:transparent " + BLEU_BORDURE
                + " transparent transparent;-fx-border-width:0 1 0 0;");

        Label titreMenu = new Label("MENU PRINCIPAL");
        titreMenu.setStyle("-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:" + ORANGE_FONCE
                + ";-fx-padding:0 0 4 6;");

        Button btAppareils = creerBoutonMenu("Appareils et estimation", appareilsView);
        Button btScenarios = creerBoutonMenu("Scénarios", scenariosView.getScenariosPane());
        Button btTableau = creerBoutonMenu("Tableau de bord", tableauBordView);
        Button btAlertes = creerBoutonMenu("Alertes et conseils", scenariosView.getAlertesPane());

        barre.getChildren().addAll(titreMenu, btAppareils, btScenarios, btTableau, btAlertes);

        BorderPane conteneur = new BorderPane();
        conteneur.setLeft(barre);
        conteneur.setCenter(appareilsView);
        conteneur.setStyle("-fx-background-color:white;");
        selectionnerMenu(btAppareils, appareilsView);
        return conteneur;
    }

    private Button creerBoutonMenu(String texte, Node contenu) {
        Button b = new Button(texte);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setWrapText(true);
        b.setOnAction(e -> selectionnerMenu(b, contenu));
        b.setOnMouseEntered(e -> {
            if (b != boutonMenuActif) {
                b.setStyle(styleBoutonMenu(false, true));
            }
        });
        b.setOnMouseExited(e -> {
            if (b != boutonMenuActif) {
                b.setStyle(styleBoutonMenu(false, false));
            }
        });
        boutonsMenu.add(b);
        return b;
    }

    private void selectionnerMenu(Button actif, Node contenu) {
        boutonMenuActif = actif;
        for (Button b : boutonsMenu) {
            b.setStyle(styleBoutonMenu(b == actif, false));
        }
        if (espacePrincipal != null) {
            espacePrincipal.setCenter(contenu);
        }
    }

    private static String styleBoutonMenu(boolean actif, boolean survol) {
        String commun = "-fx-font-weight:bold;-fx-font-size:13px;-fx-padding:12 14 12 14;"
                + "-fx-background-radius:8;-fx-border-radius:8;-fx-cursor:hand;";
        if (actif) {
            return commun + "-fx-background-color:" + BLEU + ";-fx-text-fill:white;"
                    + "-fx-border-color:transparent transparent transparent " + ORANGE + ";-fx-border-width:0 0 0 4;";
        }
        String fond = survol ? BLEU_CLAIR : "white";
        return commun + "-fx-background-color:" + fond + ";-fx-text-fill:" + BLEU_FONCE + ";"
                + "-fx-border-color:" + BLEU_BORDURE + ";";
    }

    // ------------------------------------------------------------------
    // Utilitaires partagés par toutes les vues
    // ------------------------------------------------------------------

    public static void executer(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            erreur(e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    public static void erreur(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setTitle("SamaCourant");
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirmer(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmation");
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    public static Button bouton(String texte, boolean plein) {
        Button b = new Button(texte);
        String commun = "-fx-font-weight:bold;-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-padding:7 16 7 16;-fx-cursor:hand;";
        String normal = plein
                ? "-fx-background-color:" + BLEU + ";-fx-text-fill:white;"
                : "-fx-background-color:white;-fx-text-fill:" + BLEU + ";-fx-border-color:" + BLEU + ";";
        String survol = plein
                ? "-fx-background-color:" + BLEU_FONCE + ";-fx-text-fill:white;"
                : "-fx-background-color:" + BLEU_CLAIR + ";-fx-text-fill:" + BLEU_FONCE + ";-fx-border-color:" + BLEU + ";";
        b.setStyle(normal + commun);
        b.setOnMouseEntered(e -> b.setStyle(survol + commun));
        b.setOnMouseExited(e -> b.setStyle(normal + commun));
        return b;
    }

    public static Button boutonOrange(String texte) {
        Button b = new Button(texte);
        String commun = "-fx-font-weight:bold;-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-padding:7 16 7 16;-fx-cursor:hand;";
        String normal = "-fx-background-color:" + ORANGE + ";-fx-text-fill:white;";
        String survol = "-fx-background-color:" + ORANGE_FONCE + ";-fx-text-fill:white;";
        b.setStyle(normal + commun);
        b.setOnMouseEntered(e -> b.setStyle(survol + commun));
        b.setOnMouseExited(e -> b.setStyle(normal + commun));
        return b;
    }

    public static Label titreLabel(String texte) {
        Label l = new Label(texte);
        l.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:" + BLEU_FONCE + ";");
        return l;
    }

    public static Label etiquette(String texte) {
        Label l = new Label(texte);
        l.setStyle("-fx-text-fill:" + GRIS + ";-fx-font-weight:bold;");
        return l;
    }

    public static TextField champ(String indication) {
        TextField t = new TextField();
        t.setPromptText(indication);
        t.setStyle("-fx-border-color:" + BLEU_BORDURE + ";-fx-border-radius:4;-fx-background-radius:4;");
        return t;
    }

    public static VBox carte(String titre, Node... contenu) {
        VBox v = new VBox(10);
        v.setPadding(new Insets(14));
        v.setStyle("-fx-background-color:white;-fx-border-color:" + BLEU_BORDURE
                + ";-fx-border-radius:8;-fx-background-radius:8;");
        v.getChildren().add(titreLabel(titre));
        v.getChildren().addAll(contenu);
        return v;
    }

    public static void styleTable(TableView<?> t) {
        t.setStyle("-fx-selection-bar:#BBDEFB;-fx-selection-bar-non-focused:#E3F2FD;");
        t.setPlaceholder(new Label("Aucune donnée"));
        t.skinProperty().addListener((o, a, n) -> Platform.runLater(() -> {
            for (Node h : t.lookupAll(".column-header")) {
                h.setStyle("-fx-background-color:" + BLEU + ";-fx-border-color:" + BLEU_FONCE + ";");
            }
            for (Node h : t.lookupAll(".column-header .label")) {
                h.setStyle("-fx-text-fill:white;-fx-font-weight:bold;");
            }
            Node filler = t.lookup(".filler");
            if (filler != null) {
                filler.setStyle("-fx-background-color:" + BLEU + ";");
            }
        }));
    }

    public static String fmt(double v) {
        return String.format(Locale.FRANCE, "%,.0f", v);
    }

    public static String fmt1(double v) {
        return String.format(Locale.FRANCE, "%,.1f", v);
    }

    public static double nombre(String texte, String champ) {
        try {
            return Double.parseDouble(texte.trim().replace(',', '.').replace(" ", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException(champ + " doit être un nombre.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
