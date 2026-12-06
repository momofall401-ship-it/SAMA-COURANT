package samacourant;

import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Écran d'authentification : Connexion et Création de compte. */
public class AuthView extends ScrollPane {

    private final Dao dao;
    private final Consumer<Utilisateur> onConnexionReussie;

    private final Button tabConnexion = new Button("Se connecter");
    private final Button tabInscription = new Button("Créer un compte");
    private final Label lblMessage = new Label();

    private final VBox zoneConnexion = new VBox(10);
    private final TextField tfEmailConn = Main.champ("Ex : moussa@email.com");
    private final PasswordField pfPassConn = champMotDePasse("Votre mot de passe");

    private final VBox zoneInscription = new VBox(10);
    private final TextField tfNomInsc = Main.champ("Ex : Moussa Diop");
    private final TextField tfEmailInsc = Main.champ("Ex : moussa@email.com");
    private final PasswordField pfPassInsc = champMotDePasse("Minimum 4 caractères");
    private final PasswordField pfConfirmInsc = champMotDePasse("Répétez le mot de passe");

    public AuthView(Dao dao, Consumer<Utilisateur> onConnexionReussie, Runnable onRetourAccueil) {
        this.dao = dao;
        this.onConnexionReussie = onConnexionReussie;

        setFitToWidth(true);
        setStyle("-fx-background:#F4F8FF;-fx-background-color:#F4F8FF;");

        VBox conteneur = new VBox(16);
        conteneur.setAlignment(Pos.TOP_CENTER);
        conteneur.setPadding(new Insets(26, 20, 32, 20));
        conteneur.setStyle("-fx-background-color:#F4F8FF;");

        Button btnRetour = Main.bouton("← Retour à l'accueil", false);
        btnRetour.setOnAction(e -> onRetourAccueil.run());
        HBox barreRetour = new HBox(btnRetour);
        barreRetour.setMaxWidth(450);
        barreRetour.setAlignment(Pos.CENTER_LEFT);

        VBox carte = new VBox(14);
        carte.setMaxWidth(450);
        carte.setPadding(new Insets(22, 26, 24, 26));
        carte.setStyle("-fx-background-color:white;-fx-border-color:" + Main.BLEU_BORDURE + ";"
                + "-fx-border-radius:12;-fx-background-radius:12;");

        Label titre = new Label("Accès à votre espace SamaCourant");
        titre.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";");

        // Sélecteur Connexion / Inscription
        tabConnexion.setMaxWidth(Double.MAX_VALUE);
        tabInscription.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tabConnexion, Priority.ALWAYS);
        HBox.setHgrow(tabInscription, Priority.ALWAYS);
        tabConnexion.setOnAction(e -> afficherModeConnexion(false));
        tabInscription.setOnAction(e -> afficherModeInscription());
        HBox ongletsMode = new HBox(8, tabConnexion, tabInscription);

        lblMessage.setWrapText(true);
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);

        construireZoneConnexion();
        construireZoneInscription();

        carte.getChildren().addAll(titre, ongletsMode, lblMessage, zoneConnexion, zoneInscription);
        conteneur.getChildren().addAll(barreRetour, carte);
        setContent(conteneur);

        afficherModeConnexion(false);
    }

    public void afficherModeConnexion(boolean garderMessage) {
        if (!garderMessage) {
            masquerMessage();
        }
        zoneConnexion.setVisible(true);
        zoneConnexion.setManaged(true);
        zoneInscription.setVisible(false);
        zoneInscription.setManaged(false);
        appliquerStyleOnglet(tabConnexion, true);
        appliquerStyleOnglet(tabInscription, false);
    }

    public void afficherModeInscription() {
        masquerMessage();
        zoneConnexion.setVisible(false);
        zoneConnexion.setManaged(false);
        zoneInscription.setVisible(true);
        zoneInscription.setManaged(true);
        appliquerStyleOnglet(tabConnexion, false);
        appliquerStyleOnglet(tabInscription, true);
    }

    public void reinitialiserChamps() {
        tfEmailConn.clear();
        pfPassConn.clear();
        tfNomInsc.clear();
        tfEmailInsc.clear();
        pfPassInsc.clear();
        pfConfirmInsc.clear();
        masquerMessage();
    }

    private void construireZoneConnexion() {
        Button btnValider = Main.bouton("Se connecter", true);
        btnValider.setMaxWidth(Double.MAX_VALUE);
        btnValider.setOnAction(e -> traiterConnexion());
        pfPassConn.setOnAction(e -> traiterConnexion());

        Button btnVersInsc = lienTexte("Pas encore de compte ? Créer un compte");
        btnVersInsc.setOnAction(e -> afficherModeInscription());

        zoneConnexion.getChildren().addAll(
                Main.etiquette("Adresse e-mail"),
                tfEmailConn,
                Main.etiquette("Mot de passe"),
                pfPassConn,
                btnValider,
                btnVersInsc);
    }

    private void construireZoneInscription() {
        Button btnCreer = Main.boutonOrange("Créer mon compte");
        btnCreer.setMaxWidth(Double.MAX_VALUE);
        btnCreer.setOnAction(e -> traiterInscription());
        pfConfirmInsc.setOnAction(e -> traiterInscription());

        Button btnVersConn = lienTexte("Déjà un compte ? Se connecter");
        btnVersConn.setOnAction(e -> afficherModeConnexion(false));

        zoneInscription.getChildren().addAll(
                Main.etiquette("Nom complet"),
                tfNomInsc,
                Main.etiquette("Adresse e-mail"),
                tfEmailInsc,
                Main.etiquette("Mot de passe"),
                pfPassInsc,
                Main.etiquette("Confirmer le mot de passe"),
                pfConfirmInsc,
                btnCreer,
                btnVersConn);
    }

    private void traiterConnexion() {
        masquerMessage();
        try {
            Utilisateur u = dao.connecterUtilisateur(tfEmailConn.getText(), pfPassConn.getText());
            pfPassConn.clear();
            onConnexionReussie.accept(u);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), true);
        }
    }

    private void traiterInscription() {
        masquerMessage();
        String pass = pfPassInsc.getText();
        String confirm = pfConfirmInsc.getText();
        if (!pass.equals(confirm)) {
            afficherMessage("Les deux mots de passe ne correspondent pas.", true);
            return;
        }
        try {
            Utilisateur cree = dao.inscrireUtilisateur(tfNomInsc.getText(), tfEmailInsc.getText(), pass);
            tfEmailConn.setText(cree.getEmail());
            pfPassConn.clear();
            tfNomInsc.clear();
            tfEmailInsc.clear();
            pfPassInsc.clear();
            pfConfirmInsc.clear();
            afficherMessage("Compte créé pour " + cree.getNomComplet()
                    + " ! Connectez-vous maintenant pour accéder au menu.", false);
            afficherModeConnexion(true);
            pfPassConn.requestFocus();
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), true);
        }
    }

    private void afficherMessage(String texte, boolean erreur) {
        lblMessage.setText(texte);
        String style = erreur
                ? "-fx-background-color:#FDECEA;-fx-text-fill:#B71C1C;-fx-border-color:#EF9A9A;"
                : "-fx-background-color:#E8F5E9;-fx-text-fill:#1B5E20;-fx-border-color:#A5D6A7;";
        lblMessage.setStyle(style + "-fx-padding:9 12 9 12;-fx-border-radius:6;-fx-background-radius:6;"
                + "-fx-font-weight:bold;");
        lblMessage.setVisible(true);
        lblMessage.setManaged(true);
    }

    private void masquerMessage() {
        lblMessage.setText("");
        lblMessage.setVisible(false);
        lblMessage.setManaged(false);
    }

    private static PasswordField champMotDePasse(String indication) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(indication);
        pf.setStyle("-fx-border-color:" + Main.BLEU_BORDURE + ";-fx-border-radius:4;-fx-background-radius:4;");
        return pf;
    }

    private static Button lienTexte(String texte) {
        Button b = new Button(texte);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color:transparent;-fx-text-fill:" + Main.BLEU
                + ";-fx-font-weight:bold;-fx-cursor:hand;-fx-underline:true;");
        return b;
    }

    private static void appliquerStyleOnglet(Button b, boolean actif) {
        String base = "-fx-font-weight:bold;-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-padding:8 12 8 12;-fx-cursor:hand;";
        if (actif) {
            b.setStyle(base + "-fx-background-color:" + Main.BLEU + ";-fx-text-fill:white;"
                    + "-fx-border-color:transparent transparent " + Main.ORANGE + " transparent;"
                    + "-fx-border-width:0 0 3 0;");
        } else {
            b.setStyle(base + "-fx-background-color:" + Main.BLEU_CLAIR + ";-fx-text-fill:" + Main.BLEU_FONCE
                    + ";-fx-border-color:" + Main.BLEU_BORDURE + ";");
        }
    }
}
