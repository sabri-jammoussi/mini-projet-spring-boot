package tn.iit.stages.domaine.modele;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Observation extends ElementSuivi {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeObservation type;

    @Column(nullable = false, length = 1000)
    private String contenu;

    @Column(nullable = false)
    private LocalDateTime redigeeLe;

    protected Observation() {
    }

    Observation(Stage stage, TypeObservation type, String contenu, LocalDateTime redigeeLe) {
        super(stage);
        this.type = type;
        this.contenu = contenu;
        this.redigeeLe = redigeeLe;
    }

    public TypeObservation getType() {
        return type;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getRedigeeLe() {
        return redigeeLe;
    }
}
