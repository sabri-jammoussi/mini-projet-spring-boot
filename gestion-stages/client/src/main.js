import { api } from './api.js';
import { avatar, icone } from './composants.js';
import { html } from './html.js';
import { connexion } from './vues/connexion.js';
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
const session = document.querySelector('#session');
let compte = null;
let vue = null;
let navigation = 0;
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

const monEspace = () => `#/${compte.profil === 'ENSEIGNANT' ? 'encadrant' : 'etudiant'}/${compte.id}`;

// Le serveur refuse l'espace d'une autre personne : toute autre adresse ramène donc au sien.
function adresseDansMonEspace() {
  const { hash } = location;
  if (ROUTES.some(([motif]) => motif.test(hash)) && `${hash}/`.startsWith(`${monEspace()}/`)) return hash;
  history.replaceState(null, '', monEspace());
  return monEspace();
}

async function ouvrirVue() {
  compte ??= await api.session();
  if (!compte) return connexion(naviguer);
  const adresse = adresseDansMonEspace();
  const [motif, ouvrir] = ROUTES.find(([route]) => route.test(adresse));
  return ouvrir(...adresse.match(motif).slice(1));
}

const dessinerSession = () => {
  session.innerHTML = compte
    ? html`
      <span class="personne">${avatar(compte)}<strong>${compte.nomComplet}</strong></span>
      <button class="lien" type="button">${icone('sortie')}Se déconnecter</button>`
    : '';
};

async function naviguer() {
  const numero = ++navigation;
  annoncer('');
  try {
    const suivante = await ouvrirVue();
    if (numero !== navigation) return;
    vue = suivante;
    dessiner();
    document.title = `${vue.titre} · Ligne de stage`;
  } catch (erreur) {
    if (numero !== navigation) return;
    if (sessionPerdue(erreur)) return reconnecter();
    vue = null;
    conteneur.innerHTML = html`<h1>${erreur.message}</h1><p><a href="/">Revenir à mon espace</a></p>`;
  }
  dessinerSession();
  scrollTo(0, 0);
  (conteneur.querySelector('[autofocus]') ?? conteneur).focus({ preventScroll: true });
}

const sessionPerdue = (erreur) => erreur.statut === 401 && compte !== null;

async function reconnecter() {
  compte = null;
  await naviguer();
  annoncer('Votre session a expiré, reconnectez-vous.', true);
}

async function seDeconnecter() {
  try {
    await api.deconnecter();
    compte = null;
    history.replaceState(null, '', '#/');
    await naviguer();
    annoncer('Vous êtes déconnecté.');
  } catch (erreur) {
    annoncer(erreur.message, true);
  }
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
    if (sessionPerdue(erreur)) return reconnecter();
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

session.addEventListener('click', ({ target }) => target.closest('button') && seDeconnecter());
addEventListener('hashchange', naviguer);
naviguer();
