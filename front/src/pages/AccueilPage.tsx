import { Link } from 'react-router'
import { StatutApi } from '../components/StatutApi'
import { useSante } from '../hooks/useSante'
import { etatConnexion } from '../rules/statutSante'

export function AccueilPage() {
  const { data, isLoading } = useSante()

  return (
    <main className="mx-auto max-w-xl p-8">
      <h1 className="mb-2 text-2xl font-bold">PRI-SAIN</h1>
      <p className="mb-6 text-slate-600">Surveillance de la santé des détenus</p>
      <StatutApi etat={etatConnexion(isLoading, data?.statut)} environnement={data?.environnement} />
      <Link to="/detenus" className="mt-6 inline-block underline">
        Gérer les détenus
      </Link>
    </main>
  )
}
