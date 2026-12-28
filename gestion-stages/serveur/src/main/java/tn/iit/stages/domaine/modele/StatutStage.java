package tn.iit.stages.domaine.modele;

public enum StatutStage {

    A_VENIR("À venir"),
    EN_COURS("En cours"),
    TERMINE("Terminé");

    private final String libelle;

    StatutStage(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
