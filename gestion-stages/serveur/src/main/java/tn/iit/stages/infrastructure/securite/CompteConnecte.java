package tn.iit.stages.infrastructure.securite;

import java.util.Objects;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

import tn.iit.stages.domaine.modele.Personne;

// Retient à qui appartient la session, pour n'ouvrir que l'espace de cette personne.
class CompteConnecte extends User {

    private final String role;
    private final String personneId;

    CompteConnecte(String role, Personne personne) {
        super(personne.getEmail(), Objects.requireNonNullElse(personne.getMotDePasse(), ""),
                AuthorityUtils.createAuthorityList("ROLE_" + role));
        this.role = role;
        this.personneId = personne.getId().toString();
    }

    boolean possede(String role, String personneId) {
        return this.role.equals(role) && this.personneId.equals(personneId);
    }
}
