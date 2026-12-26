import { api } from '../api.js'
import { Badge, Chargement, Vide } from '../composants.jsx'
import { formaterDateHeure, STATUTS_REUNION } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Reunions() {
  const etat = useChargement(api.reunions)
  return (
    <>
      <h1>Réunions de suivi</h1>
      <Chargement etat={etat}>
        {(reunions) => reunions.length === 0
          ? <Vide titre="Aucune réunion planifiée">Votre encadrant ajoutera ici les prochaines dates.</Vide>
          : (
            <ul className="liste">
              {reunions.map((r) => (
                <li className="carte" key={r.id}>
                  <div className="titre-carte">
                    <h2>{formaterDateHeure(r.dateHeure)}</h2>
                    <Badge statut={r.statut} libelles={STATUTS_REUNION} />
                  </div>
                  {r.lieuOuLien && <p><Lieu texte={r.lieuOuLien} /></p>}
                  {r.compteRendu && <p className="texte-libre">{r.compteRendu}</p>}
                </li>
              ))}
            </ul>
          )}
      </Chargement>
    </>
  )
}

function Lieu({ texte }) {
  return /^https?:\/\//.test(texte)
    ? <a href={texte} target="_blank" rel="noopener noreferrer">Rejoindre la réunion</a>
    : texte
}
