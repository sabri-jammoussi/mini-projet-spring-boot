export class ErreurApi extends Error {
  constructor(message, champs = {}, statut = 0) {
    super(message);
    this.champs = champs;
    this.statut = statut;
  }
}

const jeton = () => document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1] ?? '';

async function appeler(methode, chemin, corps) {
  const options = { method: methode, headers: { Accept: 'application/json' } };
  if (methode !== 'GET') {
    // Spring Security exige ce jeton pour toute écriture. Une lecture suffit à le recevoir en cookie.
    if (!jeton()) await fetch('/api/session').catch(() => null);
    options.headers['X-XSRF-TOKEN'] = jeton();
  }
  if (corps instanceof URLSearchParams) {
    options.body = corps;
  } else if (corps) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(corps);
  }
  const reponse = await fetch(`/api${chemin}`, options).catch(() => null);
  const contenu = await reponse?.json().catch(() => null);
  if (!reponse?.ok || (!contenu && reponse.status !== 204)) {
    const message = contenu?.detail ?? 'Le serveur ne répond pas, réessayez dans un instant.';
    throw new ErreurApi(message, contenu?.erreurs, reponse?.status);
  }
  return contenu;
}

const stageEncadre = (enseignant, stage) => `/enseignants/${enseignant}/stages/${stage}`;

// Sans compte enseignant ou étudiant connecté, il n'y a pas de session : ce n'est pas une panne.
const sansSession = (erreur) => {
  if ([401, 403, 404].includes(erreur.statut)) return null;
  throw erreur;
};

export const api = {
  session: () => appeler('GET', '/session').catch(sansSession),
  connecter: (identifiants) => appeler('POST', '/connexion', new URLSearchParams(identifiants)),
  deconnecter: () => appeler('POST', '/deconnexion'),

  enseignant: (id) => appeler('GET', `/enseignants/${id}`),
  etudiantsEncadres: (id) => appeler('GET', `/enseignants/${id}/etudiants`),
  stageEncadre: (id, stage) => appeler('GET', stageEncadre(id, stage)),
  planifierReunion: (id, stage, reunion) => appeler('POST', `${stageEncadre(id, stage)}/reunions`, reunion),
  modifierReunion: (id, stage, numero, reunion) => appeler('PUT', `${stageEncadre(id, stage)}/reunions/${numero}`, reunion),
  annulerReunion: (id, stage, numero) => appeler('DELETE', `${stageEncadre(id, stage)}/reunions/${numero}`),
  ajouterObservation: (id, stage, observation) => appeler('POST', `${stageEncadre(id, stage)}/observations`, observation),
  validerEtape: (id, stage, etape) => appeler('PUT', `${stageEncadre(id, stage)}/etapes/${etape}/validation`),

  monStage: (id) => appeler('GET', `/etudiants/${id}/stage`),
  declarerAvancement: (id, avancement) => appeler('POST', `/etudiants/${id}/stage/avancements`, avancement),
  deposerLivrable: (id, livrable) => appeler('POST', `/etudiants/${id}/stage/livrables`, livrable),
};
