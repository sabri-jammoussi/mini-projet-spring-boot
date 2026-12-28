package tn.iit.stages.domaine.modele;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Avancement extends ElementSuivi {

    @Column(nullable = false)
    private int pourcentage;

    @Column(nullable = false, length = 1000)
    private String travaux;

    @Column(nullable = false)
    private LocalDateTime declareLe;

    protected Avancement() {
    }

    Avancement(Stage stage, int pourcentage, String travaux, LocalDateTime declareLe) {
        super(stage);
        this.pourcentage = pourcentage;
        this.travaux = travaux;
        this.declareLe = declareLe;
    }

    public int getPourcentage() {
        return pourcentage;
    }

    public String getTravaux() {
        return travaux;
    }

    public LocalDateTime getDeclareLe() {
        return declareLe;
    }
}
