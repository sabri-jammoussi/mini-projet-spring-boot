import { api } from '../api.js';
import { avancements, champ, entete, heure, icone, journal, livrables, observations } from '../composants.js';
import { html } from '../html.js';

const sansStage = {
  titre: 'Mon stage',
  rendu: () => html`
    <div class="afficheur attente">
      <h1>Votre stage n'est pas encore enregistré</h1>
      <p class="chapo">Quand l'administration l'aura ajouté, vous suivrez ici vos étapes, vos réunions et les observations de votre encadrant.</p>
    </div>`,
};

export async function etudiant(id) {
  let stage = await api.monStage(id).catch((erreur) => {
    if (erreur.statut !== 404) throw erreur;
  });
  if (!stage) return sansStage;

  const appliquer = (message, commande) => async (donnees) => {
    stage = await commande(id, donnees);
    return message;
  };

  return {
    titre: 'Mon stage',
    rendu: () => html`
      <div class="titre"><div><h1>${stage.sujet}</h1><p class="chapo">Bonjour ${stage.etudiant.prenom}, voici où en est votre stage.</p></div></div>
      ${entete(stage)}
      <div class="colonnes">
        <section class="panneau">
          <h2>${icone('tendance')}Mon avancement</h2>
          <form data-action="declarerAvancement">
            ${champ('Pourcentage réalisé', 'pourcentage', html`<input type="number" name="pourcentage" min="0" max="100" value="${stage.pourcentage}" required>`)}
            ${champ('Travaux réalisés', 'travaux', html`<textarea name="travaux" maxlength="1000" required></textarea>`)}
            <button class="bouton">Déclarer</button>
          </form>
          ${avancements(stage)}
        </section>
        <section class="panneau">
          <h2>${icone('document')}Mes livrables</h2>
          <form data-action="deposerLivrable">
            ${champ('Titre', 'titre', html`<input name="titre" maxlength="150" required>`)}
            ${champ('Lien', 'lien', html`<input type="url" name="lien" maxlength="500" placeholder="https://">`)}
            ${champ('Description', 'description', html`<textarea name="description" maxlength="1000"></textarea>`)}
            <button class="bouton">Déposer</button>
          </form>
          ${livrables(stage)}
        </section>
        <section class="panneau"><h2>${icone('message')}Observations de mon encadrant</h2>${observations(stage)}</section>
        <section class="panneau">
          <h2>${icone('calendrier')}Mes réunions</h2>
          ${journal(stage.reunions, 'Aucune réunion planifiée.', (r) => html`
            <strong>${r.objet}</strong><time>${heure(r.dateHeure)}</time><p>${r.lieu}</p>${r.compteRendu && html`<p>${r.compteRendu}</p>`}`)}
        </section>
      </div>`,
    actions: {
      declarerAvancement: appliquer('Avancement déclaré.', api.declarerAvancement),
      deposerLivrable: appliquer('Livrable déposé.', api.deposerLivrable),
    },
  };
}
