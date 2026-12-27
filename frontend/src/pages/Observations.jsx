import { useState } from 'react'
import { api } from '../api.js'
import { Badge, Chargement, Vide } from '../composants.jsx'
import { formaterDate, TYPES_OBSERVATION } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Observations() {
  const etat = useChargement(api.observations)
  const [filtre, setFiltre] = useState('TOUTES')

  return (
    <>
      <div className="entete-page">
        <div className="entete-page-texte">
          <span className="sur-titre">Retours académiques</span>
          <h1>Observations</h1>
          <p>Consultez les remarques et recommandations formulées par votre encadrant.</p>
        </div>
      </div>

      <Chargement etat={etat}>
        {(observations) => {
          if (observations.length === 0) {
            return (
              <Vide titre="Aucune observation pour le moment">
                Les remarques de votre encadrant apparaîtront ici dès qu’il en ajoutera.
              </Vide>
            )
          }

          const nbObs = observations.filter((o) => o.type === 'OBSERVATION').length
          const nbRec = observations.filter((o) => o.type === 'RECOMMANDATION').length
          const visibles = filtre === 'TOUTES' ? observations : observations.filter((o) => o.type === filtre)

          return (
            <>
              <div className="pilules-filtre" style={{ marginBottom: '1.15rem' }}>
                <button
                  type="button"
                  className={`pilule-filtre ${filtre === 'TOUTES' ? 'actif' : ''}`}
                  onClick={() => setFiltre('TOUTES')}
                >
                  Toutes ({observations.length})
                </button>
                <button
                  type="button"
                  className={`pilule-filtre ${filtre === 'OBSERVATION' ? 'actif' : ''}`}
                  onClick={() => setFiltre('OBSERVATION')}
                >
                  Observations ({nbObs})
                </button>
                <button
                  type="button"
                  className={`pilule-filtre ${filtre === 'RECOMMANDATION' ? 'actif' : ''}`}
                  onClick={() => setFiltre('RECOMMANDATION')}
                >
                  Recommandations ({nbRec})
                </button>
              </div>

              <ul className="liste">
                {visibles.map((o) => (
                  <li className={`carte carte-observation ${o.type}`} key={o.id}>
                    <div className="carte-entete" style={{ marginBottom: '0.6rem' }}>
                      <Badge statut={o.type} libelles={TYPES_OBSERVATION} />
                      <span className="discret chiffre">{formaterDate(o.date)}</span>
                    </div>
                    <p className="texte-libre">{o.contenu}</p>
                  </li>
                ))}
              </ul>
            </>
          )
        }}
      </Chargement>
    </>
  )
}
