const ENTITES = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };

class Fragment {
  constructor(texte) {
    this.texte = texte;
  }

  toString() {
    return this.texte;
  }
}

const rendre = (valeur) => {
  if (Array.isArray(valeur)) return valeur.map(rendre).join('');
  if (valeur instanceof Fragment) return valeur.texte;
  if (valeur === null || valeur === undefined || valeur === false) return '';
  return String(valeur).replace(/[&<>"']/g, (caractere) => ENTITES[caractere]);
};

// Toute valeur interpolée est échappée, ce qui protège l'interface des injections.
export const html = (parties, ...valeurs) =>
  new Fragment(parties.reduce((texte, partie, i) => texte + rendre(valeurs[i - 1]) + partie));
