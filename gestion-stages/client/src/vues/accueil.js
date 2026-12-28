import { api } from '../api.js';
import { html } from '../html.js';

const quai = (titre, invite, route, personnes) => html`
  <section class="panneau">
    <h2>${titre}</h2>
    <label class="champ"><span>${invite}</span>
      <select data-route="${route}">
        <option value="">Choisir dans la liste</option>
        ${personnes.map((personne) => html`<option value="${personne.id}">${personne.nomComplet}</option>`)}
      </select>
    </label>
  </section>`;

export async function accueil() {
  const [enseignants, etudiants] = await Promise.all([api.enseignants(), api.etudiants()]);
  return {
    titre: 'Choisir son espace',
    rendu: () => html`
      <h1>Où allez-vous ?</h1>
      <div class="colonnes">
        ${quai('Enseignant encadrant', 'Qui êtes-vous ?', 'encadrant', enseignants)}
        ${quai('Étudiant stagiaire', 'Qui êtes-vous ?', 'etudiant', etudiants)}
      </div>`,
    surChangement: ({ dataset, value }) => {
      if (dataset.route && value) location.hash = `#/${dataset.route}/${value}`;
    },
  };
}
