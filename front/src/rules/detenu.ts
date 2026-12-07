export type SaisieDetenu = { nom: string; prenom: string; numeroEcrou: string }

export function saisieComplete({ nom, prenom, numeroEcrou }: SaisieDetenu): boolean {
  return [nom, prenom, numeroEcrou].every((champ) => champ.trim() !== '')
}
