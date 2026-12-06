package samacourant;

import java.io.IOException;
import java.io.InputStream;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Page d'accueil détaillée et illustrée présentant SamaCourant avant l'authentification. */
public class AccueilView extends ScrollPane {

    public AccueilView(Runnable onConnexion, Runnable onInscription) {
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setStyle("-fx-background:#F4F8FF;-fx-background-color:#F4F8FF;");

        VBox page = new VBox(26);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(30, 40, 44, 40));
        page.setStyle("-fx-background-color:#F4F8FF;");

        page.getChildren().addAll(
                creerHero(onConnexion, onInscription),
                creerSectionEtapes(),
                creerBlocDetail(
                        "INVENTAIRE & ESTIMATION",
                        "Visualisez la consommation réelle de chaque appareil",
                        "Enregistrez facilement tous les équipements électriques de votre foyer avec leur puissance "
                                + "en watts et leur temps d'utilisation quotidien.",
                        new String[] {
                            "Calcul automatique des kWh consommés par mois et du coût estimé en FCFA",
                            "Classement immédiat des appareils les plus énergivores (climatiseur, pompe, frigo...)",
                            "Organisation claire par pièce : Salon, Chambre, Cuisine, Bureau ou Autre"
                        },
                        "/samacourant/images/accueil_appareils.jpg",
                        true),
                creerBlocDetail(
                        "SCÉNARIOS & ÉCONOMIES",
                        "Simulez vos économies avant de changer vos habitudes",
                        "Vous vous demandez combien vous économiseriez en réduisant la climatisation d'une heure "
                                + "ou en éteignant un appareil la nuit ? Testez-le en direct.",
                        new String[] {
                            "Simulateur interactif par appareil pour ajuster les heures d'utilisation par jour",
                            "Aperçu instantané des kWh évités et du montant économisé chaque mois",
                            "Calcul réaliste basé sur les tranches tarifaires configurées dans votre base MySQL"
                        },
                        "/samacourant/images/accueil_economie.jpg",
                        false),
                creerBlocDetail(
                        "TABLEAU DE BORD & ALERTES",
                        "Anticipez votre facture et évitez les dépassements",
                        "Gardez une vue d'ensemble sur vos relevés mensuels et recevez des recommandations "
                                + "adaptées dès que votre consommation approche du seuil fixé.",
                        new String[] {
                            "Graphiques interactifs : évolution mensuelle des relevés et répartition par pièce",
                            "Seuil de budget mensuel personnalisable avec alerte visuelle en cas de dépassement",
                            "Conseils concrets ciblant vos appareils les plus coûteux pour réduire la facture"
                        },
                        "/samacourant/images/accueil_dashboard.jpg",
                        true),
                creerBandeauFinal(onConnexion, onInscription));

        setContent(page);
    }

    private VBox creerHero(Runnable onConnexion, Runnable onInscription) {
        VBox hero = new VBox(12);
        hero.setAlignment(Pos.CENTER);
        hero.setMaxWidth(940);
        hero.setPadding(new Insets(28, 32, 28, 32));
        hero.setStyle("-fx-background-color:white;-fx-border-color:" + Main.BLEU_BORDURE + ";"
                + "-fx-border-radius:14;-fx-background-radius:14;");

        ImageView logo = chargerImage("/samacourant/icone.png", 82);
        if (logo != null) {
            hero.getChildren().add(logo);
        }

        Label titre = new Label("Bienvenue sur SamaCourant");
        titre.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";");

        Label sousTitre = new Label(
                "Votre assistant pour analyser vos appareils, simuler des économies "
                        + "et garder le contrôle sur votre facture d'électricité.");
        sousTitre.setWrapText(true);
        sousTitre.setMaxWidth(700);
        sousTitre.setStyle("-fx-font-size:15px;-fx-text-fill:" + Main.GRIS + ";-fx-text-alignment:center;");

        Label pilules = new Label(
                "Suivi par appareil   •   Tarifs par tranches   •   Simulateur d'économies   •   Alertes de budget");
        pilules.setWrapText(true);
        pilules.setStyle("-fx-background-color:" + Main.BLEU_CLAIR + ";-fx-text-fill:" + Main.BLEU_FONCE
                + ";-fx-font-size:12px;-fx-font-weight:bold;-fx-padding:6 16 6 16;"
                + "-fx-background-radius:20;-fx-border-radius:20;-fx-border-color:" + Main.ORANGE + ";");

        Label noteAcces = new Label(
                "Créez un compte ou connectez-vous pour accéder au menu complet de l'application.");
        noteAcces.setWrapText(true);
        noteAcces.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + Main.ORANGE_FONCE + ";");

        Button btnConnexion = Main.bouton("Se connecter", true);
        btnConnexion.setMinWidth(180);
        btnConnexion.setOnAction(e -> onConnexion.run());

        Button btnInscription = Main.boutonOrange("Créer un compte");
        btnInscription.setMinWidth(180);
        btnInscription.setOnAction(e -> onInscription.run());

        HBox actions = new HBox(14, btnConnexion, btnInscription);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(4, 0, 0, 0));

        hero.getChildren().addAll(titre, sousTitre, pilules, noteAcces, actions);
        return hero;
    }

    private VBox creerSectionEtapes() {
        Label titreSection = new Label("Comment fonctionne SamaCourant ?");
        titreSection.setStyle("-fx-font-size:19px;-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";");

        GridPane grille = new GridPane();
        grille.setHgap(16);
        grille.setVgap(16);
        grille.setMaxWidth(940);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            cc.setHgrow(Priority.ALWAYS);
            grille.getColumnConstraints().add(cc);
        }

        grille.add(carteEtape("1", "Créez votre compte",
                "Inscrivez-vous avec votre nom et votre e-mail puis connectez-vous pour débloquer l'espace de travail."),
                0, 0);
        grille.add(carteEtape("2", "Listez vos appareils",
                "Ajoutez vos équipements ou modifiez les données existantes selon la puissance et la durée d'usage."),
                1, 0);
        grille.add(carteEtape("3", "Réduisez la facture",
                "Comparez vos relevés, testez des scénarios d'économie et suivez les alertes de seuil en FCFA."),
                2, 0);

        VBox bloc = new VBox(12, titreSection, grille);
        bloc.setAlignment(Pos.CENTER);
        bloc.setMaxWidth(940);
        return bloc;
    }

    private VBox carteEtape(String numero, String titreTexte, String texte) {
        Label badge = new Label("ÉTAPE " + numero);
        badge.setStyle("-fx-background-color:" + Main.BLEU + ";-fx-text-fill:white;"
                + "-fx-border-color:" + Main.ORANGE + ";-fx-border-width:0 0 0 4;"
                + "-fx-font-size:11px;-fx-font-weight:bold;-fx-padding:4 10 4 10;-fx-background-radius:6;");

        Label titre = new Label(titreTexte);
        titre.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";");

        Label desc = new Label(texte);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size:13px;-fx-text-fill:" + Main.GRIS + ";");

        VBox carte = new VBox(8, badge, titre, desc);
        carte.setPadding(new Insets(16));
        carte.setMinHeight(140);
        carte.setStyle("-fx-background-color:white;-fx-border-color:" + Main.BLEU_BORDURE + ";"
                + "-fx-border-radius:10;-fx-background-radius:10;");
        return carte;
    }

    private HBox creerBlocDetail(String etiquette, String titreTexte, String resume,
                                 String[] points, String cheminImage, boolean imageAGauche) {
        Label lblTag = new Label(etiquette);
        lblTag.setStyle("-fx-background-color:" + Main.ORANGE_CLAIR + ";-fx-text-fill:" + Main.ORANGE_FONCE
                + ";-fx-font-size:11px;-fx-font-weight:bold;-fx-padding:4 10 4 10;-fx-background-radius:10;");

        Label lblTitre = new Label(titreTexte);
        lblTitre.setWrapText(true);
        lblTitre.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";");

        Label lblResume = new Label(resume);
        lblResume.setWrapText(true);
        lblResume.setStyle("-fx-font-size:13px;-fx-text-fill:" + Main.GRIS + ";");

        VBox listePoints = new VBox(6);
        for (String p : points) {
            Label item = new Label("• " + p);
            item.setWrapText(true);
            item.setStyle("-fx-font-size:13px;-fx-text-fill:#2E2E2E;");
            listePoints.getChildren().add(item);
        }

        VBox colonneTexte = new VBox(10, lblTag, lblTitre, lblResume, listePoints);
        colonneTexte.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(colonneTexte, Priority.ALWAYS);

        VBox cadreImage = new VBox();
        cadreImage.setAlignment(Pos.CENTER);
        cadreImage.setPadding(new Insets(8));
        cadreImage.setStyle("-fx-background-color:white;-fx-border-color:" + Main.BLEU_BORDURE + ";"
                + "-fx-border-radius:10;-fx-background-radius:10;");
        ImageView iv = chargerImage(cheminImage, 360);
        if (iv != null) {
            cadreImage.getChildren().add(iv);
        }

        HBox ligne = new HBox(24);
        ligne.setMaxWidth(940);
        ligne.setAlignment(Pos.CENTER);
        ligne.setPadding(new Insets(22, 24, 22, 24));
        ligne.setStyle("-fx-background-color:white;-fx-border-color:" + Main.BLEU_BORDURE + ";"
                + "-fx-border-radius:12;-fx-background-radius:12;");

        if (imageAGauche) {
            ligne.getChildren().addAll(cadreImage, colonneTexte);
        } else {
            ligne.getChildren().addAll(colonneTexte, cadreImage);
        }
        return ligne;
    }

    private VBox creerBandeauFinal(Runnable onConnexion, Runnable onInscription) {
        Label titre = new Label("Prêt à maîtriser votre consommation d'électricité ?");
        titre.setWrapText(true);
        titre.setStyle("-fx-font-size:19px;-fx-font-weight:bold;-fx-text-fill:" + Main.BLEU_FONCE + ";");

        Label sousTexte = new Label(
                "Créez votre compte gratuitement en local sur votre base MySQL ou connectez-vous pour commencer.");
        sousTexte.setWrapText(true);
        sousTexte.setStyle("-fx-font-size:13px;-fx-text-fill:" + Main.GRIS + ";");

        Button btnInscrire = Main.boutonOrange("Créer mon compte");
        btnInscrire.setMinWidth(180);
        btnInscrire.setOnAction(e -> onInscription.run());

        Button btnConnecter = Main.bouton("Se connecter", true);
        btnConnecter.setMinWidth(180);
        btnConnecter.setOnAction(e -> onConnexion.run());

        HBox boutons = new HBox(14, btnInscrire, btnConnecter);
        boutons.setAlignment(Pos.CENTER);

        VBox bandeau = new VBox(12, titre, sousTexte, boutons);
        bandeau.setMaxWidth(940);
        bandeau.setAlignment(Pos.CENTER);
        bandeau.setPadding(new Insets(24));
        bandeau.setStyle("-fx-background-color:" + Main.BLEU_CLAIR + ";-fx-border-color:" + Main.ORANGE + ";"
                + "-fx-border-width:2;-fx-border-radius:12;-fx-background-radius:12;");
        return bandeau;
    }

    private ImageView chargerImage(String ressource, double largeur) {
        try (InputStream is = AccueilView.class.getResourceAsStream(ressource)) {
            if (is == null) {
                return null;
            }
            ImageView iv = new ImageView(new Image(is));
            iv.setFitWidth(largeur);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            return iv;
        } catch (IOException ignored) {
            return null;
        }
    }
}
