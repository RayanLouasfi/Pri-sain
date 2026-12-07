export type Detenu = {
  id: number
  nom: string
  prenom: string
  numeroEcrou: string
}

export type NouveauDetenu = Omit<Detenu, 'id'>

export async function recupererDetenus(): Promise<Detenu[]> {
  const reponse = await fetch('/api/detenus')
  if (!reponse.ok) {
    throw new Error(`Liste indisponible (${reponse.status})`)
  }
  return reponse.json()
}

export async function creerDetenu(detenu: NouveauDetenu): Promise<Detenu> {
  const reponse = await fetch('/api/detenus', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(detenu),
  })
  if (!reponse.ok) {
    // Le back explique le refus (numéro d'écrou déjà utilisé) dans « detail ».
    const probleme = await reponse.json().catch(() => null)
    throw new Error(reponse.status === 409 ? probleme?.detail : `Enregistrement impossible (${reponse.status})`)
  }
  return reponse.json()
}
