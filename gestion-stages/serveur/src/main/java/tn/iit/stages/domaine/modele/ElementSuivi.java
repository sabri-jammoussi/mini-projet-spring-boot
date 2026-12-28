package tn.iit.stages.domaine.modele;

import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class ElementSuivi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Stage stage;

    protected ElementSuivi() {
    }

    protected ElementSuivi(Stage stage) {
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }
}
