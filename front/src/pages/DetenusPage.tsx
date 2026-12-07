import { Link } from 'react-router'
import { FormulaireDetenu } from '../components/FormulaireDetenu'
import { ListeDetenus } from '../components/ListeDetenus'
import { useCreerDetenu, useDetenus } from '../hooks/useDetenus'

export function DetenusPage() {
  const { data, isLoading, isError } = useDetenus()
  const creation = useCreerDetenu()

  return (
    <main className="mx-auto max-w-xl p-8">
      <Link to="/" className="text-sm text-slate-600 underline">
        Accueil
      </Link>
      <h1 className="my-4 text-2xl font-bold">Détenus</h1>
      <FormulaireDetenu
        enCours={creation.isPending}
        erreur={creation.error?.message}
        onAjouter={(saisie, vider) => creation.mutate(saisie, { onSuccess: vider })}
      />
      {isLoading && <p className="text-slate-600">Chargement…</p>}
      {isError && <p className="text-red-800">La liste des détenus est indisponible.</p>}
      {data && <ListeDetenus detenus={data} />}
    </main>
  )
}
