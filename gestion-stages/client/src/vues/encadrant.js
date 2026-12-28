import { api } from '../api.js';
import { avatar, ligne, statut } from '../composants.js';
import { html } from '../html.js';

const etudiantEncadre = (enseignantId, etudiant) => html`
  <li>
    <div class="personne">
      ${avatar(etudiant)}
      <div>
        ${etudiant.stage
          ? html`<a class="sujet" href="#/encadrant/${enseignantId}/stages/${etudiant.stage.id}">${etudiant.nomComplet}</a>`
          : html`<strong>${etudiant.nomComplet}</strong>`}
        <small>${etudiant.stage ? `${etudiant.stage.sujet}, ${etudiant.stage.entreprise}` : etudiant.filiere}</small>
      </div>
    </div>
    ${etudiant.stage
      ? html`${ligne(etudiant.stage.etapes, true)}<div class="etat">${statut(etudiant.stage)}<b>${etudiant.stage.pourcentage} %</b></div>`
      : html`<p class="vide">Pas encore de stage</p>`}
  </li>`;

export async function encadrant(id) {
  const [enseignant, etudiants] = await Promise.all([api.enseignant(id), api.etudiantsEncadres(id)]);
  return {
    titre: enseignant.nomComplet,
    rendu: () => html`
      <div class="titre">
        <div class="personne">
          ${avatar(enseignant, 'grand')}
          <div><h1>Étudiants de ${enseignant.nomComplet}</h1><p class="chapo">${enseignant.specialite}</p></div>
        </div>
      </div>
      ${etudiants.length === 0
        ? html`<p class="vide">Aucun étudiant ne vous est affecté.</p>`
        : html`<ul class="lignes">${etudiants.map((etudiant) => etudiantEncadre(id, etudiant))}</ul>`}`,
  };
}
