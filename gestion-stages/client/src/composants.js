import { html } from './html.js';

const FORMAT_JOUR = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium' });
const FORMAT_HEURE = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short' });

export const icone = (nom) => html`<svg class="icone" aria-hidden="true"><use href="/icones.svg#${nom}"></use></svg>`;

export const avatar = ({ id, nomComplet }, taille = '') => html`
  <span class="avatar teinte-${id % 6} ${taille}" aria-hidden="true">${nomComplet.split(' ').slice(0, 2).map((mot) => mot[0])}</span>`;

export const jauge = (pourcentage) => html`<span class="jauge" style="--part:${pourcentage}%"></span>`;

export const jour = (date) => FORMAT_JOUR.format(new Date(date.length === 10 ? `${date}T00:00` : date));
export const heure = (date) => FORMAT_HEURE.format(new Date(date));

export const prochaineEtape = (etapes) => etapes.find((etape) => !etape.validee);

export const ligne = (etapes, compacte = false) => html`
  <ol class="ligne ${compacte && 'compacte'}">
    ${etapes.map((etape) => {
      const prochaine = etape === prochaineEtape(etapes);
      return html`
        <li class="${etape.validee ? 'validee' : prochaine && 'prochaine'}" title="${etape.libelle}">
          <span class="nom">${etape.libelle}</span>
          <span class="date">${etape.validee ? jour(etape.dateValidation) : prochaine ? 'prochaine étape' : 'à venir'}</span>
        </li>`;
    })}
  </ol>`;

export const statut = (stage) => html`<span class="statut ${stage.statut}">${stage.libelleStatut}</span>`;

export const champ = (libelle, nom, controle) => html`
  <label class="champ"><span>${libelle}</span>${controle}<span class="erreur" data-erreur="${nom}"></span></label>`;

export const journal = (elements, vide, rendu) =>
  elements.length === 0
    ? html`<p class="vide">${vide}</p>`
    : html`<ul class="journal">${[...elements].reverse().map((element) => html`<li>${rendu(element)}</li>`)}</ul>`;

export const entete = (stage) => html`
  <section class="afficheur">
    ${ligne(stage.etapes)}
    <dl class="identite">
      <div><dt>Étudiant</dt><dd>${stage.etudiant.nomComplet}</dd></div>
      <div><dt>Encadrant</dt><dd>${stage.etudiant.encadrant?.nomComplet ?? 'Non affecté'}</dd></div>
      <div><dt>Entreprise</dt><dd>${stage.entreprise.raisonSociale}, ${stage.entreprise.ville}</dd></div>
      <div><dt>Période</dt><dd>${jour(stage.dateDebut)} – ${jour(stage.dateFin)}</dd></div>
      <div><dt>Avancement</dt><dd>${stage.pourcentage} %${jauge(stage.pourcentage)}</dd></div>
      <div><dt>Statut</dt><dd>${statut(stage)}</dd></div>
    </dl>
  </section>`;

export const avancements = (stage) =>
  journal(stage.avancements, 'Aucun avancement déclaré.', (a) => html`
    <strong>${a.pourcentage} %</strong><time>${jour(a.declareLe)}</time><p>${a.travaux}</p>`);

export const livrables = (stage) =>
  journal(stage.livrables, 'Aucun livrable déposé.', (l) => html`
    <strong>${l.titre}</strong><time>${jour(l.deposeLe)}</time>
    ${l.description && html`<p>${l.description}</p>`}
    ${l.lien && html`<a href="${l.lien}" target="_blank" rel="noopener">Ouvrir le lien</a>`}`);

export const observations = (stage) =>
  journal(stage.observations, 'Aucune observation pour le moment.', (o) => html`
    <strong>${o.libelle}</strong><time>${jour(o.redigeeLe)}</time><p>${o.contenu}</p>`);
