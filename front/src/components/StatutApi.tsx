import type { EtatConnexion } from '../rules/statutSante'
import { libelleEtat } from '../rules/statutSante'

const couleurs: Record<EtatConnexion, string> = {
  CHARGEMENT: 'bg-slate-100 text-slate-700',
  CONNECTE: 'bg-emerald-100 text-emerald-800',
  INDISPONIBLE: 'bg-red-100 text-red-800',
}

export function StatutApi({ etat, environnement }: { etat: EtatConnexion; environnement?: string }) {
  return (
    <div className={`rounded-lg px-4 py-3 font-medium ${couleurs[etat]}`}>
      {libelleEtat(etat)}
      {environnement && <span className="ml-2 text-sm opacity-75">({environnement})</span>}
    </div>
  )
}
