import { useState } from 'react'
import type { SaisieDetenu } from '../rules/detenu'
import { saisieComplete } from '../rules/detenu'

const vide: SaisieDetenu = { nom: '', prenom: '', numeroEcrou: '' }

const champs = [
  { cle: 'nom', libelle: 'Nom', longueurMax: 100 },
  { cle: 'prenom', libelle: 'Prénom', longueurMax: 100 },
  { cle: 'numeroEcrou', libelle: "Numéro d'écrou", longueurMax: 30 },
] as const

type Props = {
  enCours: boolean
  erreur?: string
  onAjouter: (saisie: SaisieDetenu, vider: () => void) => void
}

export function FormulaireDetenu({ enCours, erreur, onAjouter }: Props) {
  const [saisie, setSaisie] = useState(vide)

  return (
    <form
      className="mb-8 grid gap-3"
      onSubmit={(evenement) => {
        evenement.preventDefault()
        onAjouter(saisie, () => setSaisie(vide))
      }}
    >
      {champs.map(({ cle, libelle, longueurMax }) => (
        <label key={cle} className="grid gap-1 text-sm font-medium">
          {libelle}
          <input
            className="rounded-lg border border-slate-300 px-3 py-2 font-normal"
            maxLength={longueurMax}
            value={saisie[cle]}
            onChange={(evenement) => setSaisie({ ...saisie, [cle]: evenement.target.value })}
          />
        </label>
      ))}
      <button
        className="rounded-lg bg-slate-900 px-4 py-2 font-medium text-white disabled:opacity-40"
        disabled={enCours || !saisieComplete(saisie)}
      >
        Ajouter
      </button>
      {erreur && (
        <p role="alert" className="rounded-lg bg-red-100 px-4 py-3 text-red-800">
          {erreur}
        </p>
      )}
    </form>
  )
}
