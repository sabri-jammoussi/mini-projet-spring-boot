export class ErreurApi extends Error {
  constructor(message, champs = {}) {
    super(message);
    this.champs = champs;
  }
}

async function appeler(methode, chemin, corps) {
  const options = { method: methode, headers: { Accept: 'application/json' } };
  if (corps) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(corps);
  }
  const reponse = await fetch(`/api${chemin}`, options).catch(() => null);
  const contenu = await reponse?.json().catch(() => null);
  if (!reponse?.ok || !contenu) {
    throw new ErreurApi(contenu?.detail ?? 'Le serveur ne répond pas, réessayez dans un instant.', contenu?.erreurs);
  }
  return contenu;
}

const stageEncadre = (enseignant, stage) => `/enseignants/${enseignant}/stages/${stage}`;

export const api = {
  chercherEnseignants: (texte) => appeler('GET', `/enseignants?recherche=${encodeURIComponent(texte)}`),
  enseignant: (id) => appeler('GET', `/enseignants/${id}`),
  chercherEtudiants: (texte) => appeler('GET', `/etudiants?recherche=${encodeURIComponent(texte)}`),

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
