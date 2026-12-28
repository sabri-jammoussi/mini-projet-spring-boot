import { api } from '../api.js';
import { icone } from '../composants.js';
import { html } from '../html.js';
import { naviguerAuClavier, recherche } from '../recherche.js';

const quai = (symbole, titre, champ) => html`
  <section class="panneau">
    <h2>${icone(symbole)}${titre}</h2>
    ${champ.rendu()}
  </section>`;

export function accueil() {
  const champs = {
    encadrant: recherche({
      route: 'encadrant',
      libelle: 'Qui êtes-vous ?',
      exemple: 'Tapez votre nom',
      chercher: api.chercherEnseignants,
      detail: ({ specialite }) => specialite,
    }),
    etudiant: recherche({
      route: 'etudiant',
      libelle: 'Qui êtes-vous ?',
      exemple: 'Tapez votre nom ou votre matricule',
      chercher: api.chercherEtudiants,
      detail: ({ matricule, filiere }) => `${matricule} · ${filiere}`,
    }),
  };
  return {
    titre: 'Choisir son espace',
    rendu: () => html`
      <div class="afficheur accueil">
        <h1>Où allez-vous ?</h1>
        <p class="chapo">Cherchez votre nom pour ouvrir votre espace.</p>
        <div class="colonnes">
          ${quai('enseignant', 'Enseignant encadrant', champs.encadrant)}
          ${quai('etudiant', 'Étudiant stagiaire', champs.etudiant)}
        </div>
      </div>`,
    surSaisie: (element) => {
      const bloc = element.closest('.recherche');
      champs[bloc.dataset.route].surSaisie(element, bloc.querySelector('.resultats'));
    },
    surTouche: naviguerAuClavier,
  };
}
