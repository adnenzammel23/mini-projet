import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { Barres, Chargement } from '../composants.jsx'
import { IconeEncadrant, IconeEntreprise, IconeStage, IconeTableauBord } from '../icons.jsx'
import { STATUTS_STAGE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

const COULEURS_STATUT = {
  PLANIFIE: '#64748b',
  EN_COURS: '#2563eb',
  TERMINE: '#10b981',
  ANNULE: '#e11d48',
}

export default function TableauDeBord() {
  const etat = useChargement(api.statistiques)

  return (
    <>
      <div className="entete-page">
        <div className="entete-page-texte">
          <span className="sur-titre">Vue d’ensemble</span>
          <h1>Tableau de bord</h1>
          <p>Indicateurs clés, répartition des statuts et partenaires académiques.</p>
        </div>
        <Link className="bouton or" to="/stages">
          <IconeStage width={16} height={16} />
          Consulter tous les stages
        </Link>
      </div>

      <Chargement etat={etat}>
        {(stats) => {
          const total = stats.total || 0
          return (
            <>
              <ul className="tuiles-kpi">
                <li className="tuile-kpi hero">
                  <Link to="/stages">
                    <div className="kpi-haut">
                      <span className="kpi-label">Total des stages</span>
                      <IconeTableauBord width={18} height={18} style={{ color: '#facc15' }} />
                    </div>
                    <strong className="kpi-valeur">{total}</strong>
                    <span className="kpi-part" style={{ color: '#cbd5e1' }}>Toutes promotions confondues</span>
                  </Link>
                </li>

                {Object.entries(STATUTS_STAGE).map(([statut, libelle]) => {
                  const val = stats.parStatut[statut] ?? 0
                  const part = total > 0 ? Math.round((val / total) * 100) : 0
                  return (
                    <li
                      className="tuile-kpi"
                      key={statut}
                      style={{ borderTop: `3px solid ${COULEURS_STATUT[statut]}`, borderRadius: 'var(--rayon)' }}
                    >
                      <Link to={`/stages?statut=${statut}`}>
                        <div className="kpi-haut">
                          <span className="kpi-label">{libelle}</span>
                          <span
                            className="legende-carre"
                            style={{ background: COULEURS_STATUT[statut] }}
                            aria-hidden="true"
                          />
                        </div>
                        <strong className="kpi-valeur">{val}</strong>
                        <span className="kpi-part chiffre">{part} % du total</span>
                      </Link>
                    </li>
                  )
                })}
              </ul>

              <section className="carte">
                <div className="carte-entete">
                  <h2>Répartition par statut</h2>
                  <span className="discret chiffre">{total} stages au total</span>
                </div>
                <div className="barre-segmentee" role="img" aria-label="Répartition des stages par statut">
                  {Object.keys(STATUTS_STAGE).map((statut) => {
                    const val = stats.parStatut[statut] ?? 0
                    const pct = total > 0 ? (val / total) * 100 : 0
                    if (pct === 0) return null
                    return (
                      <div
                        key={statut}
                        className={`segment-statut segment-${statut}`}
                        style={{ width: `${pct}%` }}
                        title={`${STATUTS_STAGE[statut]} : ${val} (${Math.round(pct)} %)`}
                      />
                    )
                  })}
                </div>
                <div className="legende-statuts">
                  {Object.entries(STATUTS_STAGE).map(([statut, libelle]) => {
                    const val = stats.parStatut[statut] ?? 0
                    const pct = total > 0 ? Math.round((val / total) * 100) : 0
                    return (
                      <span className="legende-item" key={statut}>
                        <span className="legende-carre" style={{ background: COULEURS_STATUT[statut] }} />
                        <span>{libelle} : <strong className="chiffre">{val}</strong> ({pct}%)</span>
                      </span>
                    )
                  })}
                </div>
              </section>

              <div className="deux-colonnes">
                <Barres
                  titre="Stages par entreprise"
                  icone={<IconeEntreprise />}
                  valeurs={stats.parEntreprise}
                />
                <Barres
                  titre="Stages par enseignant"
                  icone={<IconeEncadrant />}
                  valeurs={stats.parEnseignant}
                />
              </div>
            </>
          )
        }}
      </Chargement>
    </>
  )
}
