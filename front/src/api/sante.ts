export type Sante = {
  statut: string
  application: string
  environnement: string
}

export async function recupererSante(): Promise<Sante> {
  const reponse = await fetch('/api/sante')
  if (!reponse.ok) {
    throw new Error(`API indisponible (${reponse.status})`)
  }
  return reponse.json()
}
