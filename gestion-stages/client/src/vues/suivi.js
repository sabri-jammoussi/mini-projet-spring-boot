import { api } from '../api.js';
import { avancements, champ, entete, heure, journal, livrables, observations, prochaineEtape } from '../composants.js';
import { html } from '../html.js';

const formulaireReunion = (reunion) => html`
  <form data-action="${reunion ? 'modifierReunion' : 'planifierReunion'}" data-numero="${reunion?.id}">
    <h3>${reunion ? 'Modifier la réunion' : 'Planifier une réunion'}</h3>
    ${champ('Date et heure', 'dateHeure', html`<input type="datetime-local" name="dateHeure" value="${reunion?.dateHeure.slice(0, 16)}" required>`)}
    ${champ('Objet', 'objet', html`<input name="objet" maxlength="200" value="${reunion?.objet}" required>`)}
    ${champ('Lieu', 'lieu', html`<input name="lieu" maxlength="150" value="${reunion?.lieu}" required>`)}
    ${champ('Compte rendu (facultatif)', 'compteRendu', html`<textarea name="compteRendu" maxlength="1000">${reunion?.compteRendu}</textarea>`)}
    <div class="commandes">
      <button class="bouton">${reunion ? 'Enregistrer' : 'Planifier'}</button>
      ${reunion && html`<button type="button" class="lien" data-action="fermerReunion">Annuler</button>`}
    </div>
  </form>`;

const carteReunion = (reunion) => html`
  <strong>${reunion.objet}</strong><time>${heure(reunion.dateHeure)}</time>
  <p>${reunion.lieu}</p>
  ${reunion.compteRendu && html`<p>${reunion.compteRendu}</p>`}
  <div class="actions">
    <button class="lien" data-action="ouvrirReunion" data-numero="${reunion.id}">Modifier</button>
    <button class="lien danger" data-action="annulerReunion" data-numero="${reunion.id}">Supprimer</button>
  </div>`;

export async function suivi(id, stageId) {
  let stage = await api.stageEncadre(id, stageId);
  let reunionOuverte = null;

  const appliquer = (message, commande) => async (donnees, dataset) => {
    stage = await commande(donnees, dataset);
    reunionOuverte = null;
    return message;
  };

  const supprimerReunion = appliquer('Réunion supprimée.', (_, { numero }) => api.annulerReunion(id, stageId, numero));

  return {
    titre: stage.sujet,
    rendu: () => {
      const prochaine = prochaineEtape(stage.etapes);
      return html`
        <p><a href="#/encadrant/${id}">Tous mes étudiants</a></p>
        <div class="titre">
          <h1>${stage.sujet}</h1>
          ${prochaine && html`<button class="bouton" data-action="validerEtape" data-etape="${prochaine.type}">Valider « ${prochaine.libelle} »</button>`}
        </div>
        ${entete(stage)}
        <div class="colonnes">
          <section class="panneau">
            <h2>Observations et recommandations</h2>
            <form data-action="ajouterObservation">
              ${champ('Type', 'type', html`
                <select name="type"><option value="OBSERVATION">Observation</option><option value="RECOMMANDATION">Recommandation</option></select>`)}
              ${champ('Contenu', 'contenu', html`<textarea name="contenu" maxlength="1000" required></textarea>`)}
              <button class="bouton">Ajouter</button>
            </form>
            ${observations(stage)}
          </section>
          <section class="panneau">
            <h2>Réunions de suivi</h2>
            ${formulaireReunion(reunionOuverte)}
            ${journal(stage.reunions, 'Aucune réunion planifiée.', carteReunion)}
          </section>
          <section class="panneau"><h2>Avancement déclaré</h2>${avancements(stage)}</section>
          <section class="panneau"><h2>Livrables</h2>${livrables(stage)}</section>
        </div>`;
    },
    actions: {
      validerEtape: appliquer('Étape validée.', (_, { etape }) => api.validerEtape(id, stageId, etape)),
      ajouterObservation: appliquer('Observation ajoutée.', (donnees) => api.ajouterObservation(id, stageId, donnees)),
      planifierReunion: appliquer('Réunion planifiée.', (donnees) => api.planifierReunion(id, stageId, donnees)),
      modifierReunion: appliquer('Réunion modifiée.', (donnees, { numero }) => api.modifierReunion(id, stageId, numero, donnees)),
      annulerReunion: (donnees, dataset) => confirm('Supprimer cette réunion ?') && supprimerReunion(donnees, dataset),
      ouvrirReunion: (_, { numero }) => {
        reunionOuverte = stage.reunions.find((reunion) => reunion.id === Number(numero));
      },
      fermerReunion: () => {
        reunionOuverte = null;
      },
    },
  };
}
