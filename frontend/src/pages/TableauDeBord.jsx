import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { Barres, Chargement } from '../composants.jsx'
import { STATUTS_STAGE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function TableauDeBord() {
  const etat = useChargement(api.statistiques)
  return (
    <>
      <h1>Tableau de bord</h1>
      <Chargement etat={etat}>
        {(stats) => (
          <>
            <ul className="tuiles">
              <li><Link to="/stages"><strong>{stats.total}</strong><span>Tous les stages</span></Link></li>
              {Object.entries(STATUTS_STAGE).map(([statut, libelle]) => (
                <li key={statut}>
                  <Link to={`/stages?statut=${statut}`}><strong>{stats.parStatut[statut] ?? 0}</strong><span>{libelle}</span></Link>
                </li>
              ))}
            </ul>
            <div className="deux-colonnes">
              <Barres titre="Stages par entreprise" valeurs={stats.parEntreprise} />
              <Barres titre="Stages par enseignant" valeurs={stats.parEnseignant} />
            </div>
          </>
        )}
      </Chargement>
    </>
  )
}
