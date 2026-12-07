import type { Detenu } from '../api/detenus'

export function ListeDetenus({ detenus }: { detenus: Detenu[] }) {
  if (detenus.length === 0) {
    return <p className="text-slate-600">Aucun détenu enregistré.</p>
  }
  return (
    <table className="w-full text-left">
      <thead className="border-b border-slate-300 text-sm text-slate-600">
        <tr>
          <th className="py-2">Nom</th>
          <th>Prénom</th>
          <th>N° d'écrou</th>
        </tr>
      </thead>
      <tbody>
        {detenus.map((detenu) => (
          <tr key={detenu.id} className="border-b border-slate-100">
            <td className="py-2">{detenu.nom}</td>
            <td>{detenu.prenom}</td>
            <td>{detenu.numeroEcrou}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
