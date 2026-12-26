import { api } from '../api.js'
import { Badge, Chargement, Vide } from '../composants.jsx'
import { formaterDate, TYPES_OBSERVATION } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Observations() {
  const etat = useChargement(api.observations)
  return (
    <>
      <h1>Observations</h1>
      <Chargement etat={etat}>
        {(observations) => observations.length === 0
          ? <Vide titre="Aucune observation pour le moment">Les remarques de votre encadrant apparaîtront ici.</Vide>
          : (
            <ul className="liste">
              {observations.map((o) => (
                <li className="carte" key={o.id}>
                  <div className="titre-carte">
                    <Badge statut={o.type} libelles={TYPES_OBSERVATION} />
                    <span className="discret">{formaterDate(o.date)}</span>
                  </div>
                  <p className="texte-libre">{o.contenu}</p>
                </li>
              ))}
            </ul>
          )}
      </Chargement>
    </>
  )
}
