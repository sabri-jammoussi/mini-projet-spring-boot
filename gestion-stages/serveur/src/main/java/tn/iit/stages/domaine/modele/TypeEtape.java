package tn.iit.stages.domaine.modele;

public enum TypeEtape {

    DEMARRAGE("Démarrage"),
    CAHIER_DES_CHARGES("Cahier des charges"),
    REALISATION("Réalisation"),
    RAPPORT("Rapport"),
    SOUTENANCE("Soutenance");

    private final String libelle;

    TypeEtape(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
