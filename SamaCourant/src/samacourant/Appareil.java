package samacourant;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** Modèle d'un appareil électrique (propriétés JavaFX). */
public class Appareil {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final DoubleProperty puissanceW = new SimpleDoubleProperty();
    private final DoubleProperty heuresJour = new SimpleDoubleProperty();
    private final IntegerProperty joursMois = new SimpleIntegerProperty();
    private final StringProperty piece = new SimpleStringProperty();

    public Appareil(int id, String nom, double puissanceW, double heuresJour, int joursMois, String piece) {
        this.id.set(id);
        this.nom.set(nom);
        this.puissanceW.set(puissanceW);
        this.heuresJour.set(heuresJour);
        this.joursMois.set(joursMois);
        this.piece.set(piece);
    }

    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    public String getNom() { return nom.get(); }
    public void setNom(String v) { nom.set(v); }
    public StringProperty nomProperty() { return nom; }

    public double getPuissanceW() { return puissanceW.get(); }
    public void setPuissanceW(double v) { puissanceW.set(v); }
    public DoubleProperty puissanceWProperty() { return puissanceW; }

    public double getHeuresJour() { return heuresJour.get(); }
    public void setHeuresJour(double v) { heuresJour.set(v); }
    public DoubleProperty heuresJourProperty() { return heuresJour; }

    public int getJoursMois() { return joursMois.get(); }
    public void setJoursMois(int v) { joursMois.set(v); }
    public IntegerProperty joursMoisProperty() { return joursMois; }

    public String getPiece() { return piece.get(); }
    public void setPiece(String v) { piece.set(v); }
    public StringProperty pieceProperty() { return piece; }

    @Override
    public String toString() {
        return getNom();
    }
}
