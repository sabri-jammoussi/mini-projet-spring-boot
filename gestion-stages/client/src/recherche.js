import { avatar, icone } from './composants.js';
import { html } from './html.js';

const DELAI = 300;
const MAXIMUM = 6;

// Attend une pause dans la frappe, pour ne pas interroger le serveur à chaque lettre.
const debounce = (action, delai) => {
  let minuterie;
  return (...parametres) => {
    clearTimeout(minuterie);
    minuterie = setTimeout(action, delai, ...parametres);
  };
};

const resultats = (personnes, route, detail) =>
  personnes.length === 0
    ? html`<p class="vide">Aucun résultat, vérifiez l'orthographe.</p>`
    : html`
      <ul>
        ${personnes.slice(0, MAXIMUM).map((personne) => html`
          <li><a class="personne" href="#/${route}/${personne.id}">
            ${avatar(personne)}<div><strong>${personne.nomComplet}</strong><small>${detail(personne)}</small></div>
          </a></li>`)}
      </ul>
      ${personnes.length > MAXIMUM && html`<p class="suite">${MAXIMUM} résultats sur ${personnes.length} : précisez votre recherche.</p>`}`;

// Champ de recherche d'une personne : chaque résultat ouvre l'espace `route`.
export function recherche({ route, libelle, exemple, chercher, detail }) {
  const actualiser = debounce(async (champ, zone) => {
    const saisie = champ.value;
    const contenu = saisie.trim() && (await chercher(saisie.trim()).then(
      (personnes) => resultats(personnes, route, detail),
      (erreur) => html`<p class="vide">${erreur.message}</p>`,
    ));
    // Une réponse arrivée après une nouvelle frappe est périmée.
    if (champ.value !== saisie) return;
    zone.innerHTML = contenu;
    zone.ariaBusy = 'false';
  }, DELAI);

  return {
    rendu: () => html`
      <div class="recherche" data-route="${route}">
        <label class="champ"><span>${libelle}</span>
          <input type="search" placeholder="${exemple}" autocomplete="off" spellcheck="false">${icone('recherche')}
        </label>
        <div class="resultats" aria-live="polite" aria-busy="false"></div>
      </div>`,
    surSaisie: (champ, zone) => {
      zone.ariaBusy = 'true';
      actualiser(champ, zone);
    },
  };
}

// Flèches pour parcourir les résultats, Entrée pour ouvrir, Échap pour revenir au champ.
export function naviguerAuClavier(evenement) {
  const { key, target } = evenement;
  const bloc = target.closest('.recherche');
  if (!bloc) return;
  const champ = bloc.querySelector('input');
  const zone = bloc.querySelector('.resultats');
  const arrets = [champ, ...zone.querySelectorAll('a')];
  const position = arrets.indexOf(target);
  let suivant;
  if (key === 'ArrowDown') suivant = arrets[position + 1];
  else if (key === 'ArrowUp') suivant = arrets[position - 1];
  else if (key === 'Escape' && target !== champ) suivant = champ;
  else if (key === 'Enter' && target === champ && zone.ariaBusy === 'false') {
    if (arrets.length === 2) location.hash = arrets[1].hash;
    else suivant = arrets[1];
  }
  if (!suivant) return;
  evenement.preventDefault();
  suivant.focus();
}
