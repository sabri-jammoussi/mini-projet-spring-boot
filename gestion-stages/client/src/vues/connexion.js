import { api, ErreurApi } from '../api.js';
import { champ } from '../composants.js';
import { html } from '../html.js';

// Le compte décide de l'espace ouvert : enseignant et étudiant utilisent le même formulaire.
export function connexion(ouvrirMonEspace) {
  return {
    titre: 'Connexion',
    rendu: () => html`
      <div class="connexion">
        <aside class="vitrine">
          <span class="enseigne"><img src="/logo.svg" width="36" height="36" alt=""><span>Ligne de stage<small>Institut International de Technologie</small></span></span>
          <svg class="plan" viewBox="0 0 590 360" role="img" aria-label="Les cinq étapes d'un stage, du démarrage à la soutenance">
            <g fill="none" stroke-width="7" stroke-linecap="round" stroke-linejoin="round">
              <path d="M-60 120H150L240 210H330L420 300H680" stroke="#4262eb" opacity=".55"/>
              <path d="M150 -60V420" stroke="#dfe5f5" opacity=".18"/>
              <path d="M30 300H130L220 210H330L420 120H560" stroke="#f6a21a"/>
            </g>
            <circle cx="30" cy="300" r="9" fill="#0b1226" stroke="#f6a21a" stroke-width="5"/><text x="30" y="334" text-anchor="start">Démarrage</text>
            <circle cx="175" cy="255" r="9" fill="#0b1226" stroke="#f6a21a" stroke-width="5"/><text x="192" y="278" text-anchor="start">Cahier des charges</text>
            <circle cx="275" cy="210" r="9" fill="#0b1226" stroke="#f6a21a" stroke-width="5"/><text x="275" y="244" text-anchor="start">Réalisation</text>
            <circle cx="375" cy="165" r="9" fill="#0b1226" stroke="#f6a21a" stroke-width="5"/><text x="392" y="188" text-anchor="start">Rapport</text>
            <circle cx="560" cy="120" r="9" fill="#0b1226" stroke="#f6a21a" stroke-width="5"/><text x="560" y="96" text-anchor="end">Soutenance</text>
            <circle class="train" r="7" fill="#fff"/>
          </svg>
          <p class="accroche">Votre stage, étape par étape.</p>
        </aside>
        <div class="guichet">
          <div class="acces">
            <h1>Espace encadrants et étudiants</h1>
            <p class="chapo">Connectez-vous pour suivre vos stages.</p>
            <form data-action="seConnecter">
              <p class="avis echec" role="alert" data-erreur="connexion"></p>
              ${champ('E-mail', 'email', html`<input type="email" name="email" autocomplete="username" required autofocus>`)}
              ${champ('Mot de passe', 'motDePasse', html`<input type="password" name="motDePasse" autocomplete="current-password" required>`)}
              <button class="bouton">Se connecter</button>
            </form>
            <a href="/admin">Administration pédagogique</a>
          </div>
        </div>
      </div>`,
    actions: {
      seConnecter: async (identifiants) => {
        await api.connecter(identifiants).catch((erreur) => {
          throw erreur.statut === 401 ? new ErreurApi('', { connexion: erreur.message }) : erreur;
        });
        await ouvrirMonEspace();
      },
    },
  };
}
