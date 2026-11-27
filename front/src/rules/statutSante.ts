export type EtatConnexion = 'CHARGEMENT' | 'CONNECTE' | 'INDISPONIBLE'

/** Déduit l'état affiché à partir de la réponse de l'API (fonction pure). */
export function etatConnexion(enChargement: boolean, statut: string | undefined): EtatConnexion {
  if (enChargement) return 'CHARGEMENT'
  return statut === 'OK' ? 'CONNECTE' : 'INDISPONIBLE'
}

export function libelleEtat(etat: EtatConnexion): string {
  switch (etat) {
    case 'CHARGEMENT':
      return 'Connexion à l’API…'
    case 'CONNECTE':
      return 'API connectée'
    case 'INDISPONIBLE':
      return 'API indisponible'
  }
}
