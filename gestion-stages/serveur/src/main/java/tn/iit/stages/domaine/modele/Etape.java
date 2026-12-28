package tn.iit.stages.domaine.modele;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Etape extends ElementSuivi {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeEtape type;

    @Column(nullable = false)
    private int rang;

    private LocalDate dateValidation;

    protected Etape() {
    }

    Etape(Stage stage, TypeEtape type) {
        super(stage);
        this.type = type;
        this.rang = type.ordinal();
    }

    void valider(LocalDate date) {
        this.dateValidation = date;
    }

    public boolean estValidee() {
        return dateValidation != null;
    }

    public TypeEtape getType() {
        return type;
    }

    public LocalDate getDateValidation() {
        return dateValidation;
    }
}
