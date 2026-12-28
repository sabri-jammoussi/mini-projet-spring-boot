import { html } from './html.js';
import { accueil } from './vues/accueil.js';
import { encadrant } from './vues/encadrant.js';
import { etudiant } from './vues/etudiant.js';
import { suivi } from './vues/suivi.js';

const ROUTES = [
  [/^#\/encadrant\/(\d+)\/stages\/(\d+)$/, suivi],
  [/^#\/encadrant\/(\d+)$/, encadrant],
  [/^#\/etudiant\/(\d+)$/, etudiant],
];

const conteneur = document.querySelector('#vue');
const annonce = document.querySelector('#annonce');
let vue = null;
let occupe = false;

const dessiner = () => {
  conteneur.innerHTML = vue.rendu();
};

const cle = ({ dataset }) => `${dataset.action}-${dataset.numero}`;

// Un redessin conserve les brouillons des autres formulaires.
function redessiner(envoye) {
  const brouillons = [...conteneur.querySelectorAll('form')]
    .filter((formulaire) => formulaire !== envoye)
    .map((formulaire) => [cle(formulaire), new FormData(formulaire)]);
  dessiner();
  conteneur.querySelectorAll('form').forEach((formulaire) => {
    const brouillon = brouillons.find(([nom]) => nom === cle(formulaire))?.[1] ?? [];
    for (const [nom, valeur] of brouillon) formulaire.elements[nom].value = valeur;
  });
}

const annoncer = (message, echec = false) => {
  annonce.textContent = message || '';
  annonce.classList.toggle('echec', echec);
};

async function naviguer() {
  const adresse = location.hash;
  const [motif, ouvrir] = ROUTES.find(([route]) => route.test(adresse)) ?? [null, accueil];
  annoncer('');
  try {
    const suivante = await ouvrir(...(motif ? adresse.match(motif).slice(1) : []));
    if (adresse !== location.hash) return;
    vue = suivante;
    dessiner();
    document.title = `${vue.titre} · Ligne de stage`;
  } catch (erreur) {
    vue = null;
    conteneur.innerHTML = html`<h1>${erreur.message}</h1><p><a href="#/">Revenir au choix de l'espace</a></p>`;
  }
  scrollTo(0, 0);
  conteneur.focus({ preventScroll: true });
}

async function executer(element, donnees) {
  if (occupe) return;
  occupe = true;
  const formulaire = element.closest('form');
  formulaire?.querySelectorAll('[data-erreur]').forEach((zone) => (zone.textContent = ''));
  try {
    const message = await vue.actions[element.dataset.action](donnees, element.dataset);
    redessiner(formulaire);
    annoncer(message);
  } catch (erreur) {
    annoncer(erreur.message, true);
    Object.entries(erreur.champs ?? {}).forEach(([nom, texte]) => {
      const zone = formulaire?.querySelector(`[data-erreur="${nom}"]`);
      if (zone) zone.textContent = texte;
    });
  } finally {
    occupe = false;
  }
}

conteneur.addEventListener('submit', (evenement) => {
  evenement.preventDefault();
  executer(evenement.target, Object.fromEntries(new FormData(evenement.target)));
});

conteneur.addEventListener('click', ({ target }) => {
  const bouton = target.closest('button[data-action]');
  if (bouton) executer(bouton);
});

conteneur.addEventListener('input', ({ target }) => vue?.surSaisie?.(target));
conteneur.addEventListener('keydown', (evenement) => vue?.surTouche?.(evenement));
addEventListener('hashchange', naviguer);
naviguer();
