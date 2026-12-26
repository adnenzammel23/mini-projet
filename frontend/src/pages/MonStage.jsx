import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { Badge, Chargement, Progression } from '../composants.jsx'
import { formaterDate, STATUTS_ETAPE, STATUTS_STAGE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function MonStage() {
  const etat = useChargement(api.monStage)
  return <Chargement etat={etat}>{(stage) => <Detail stage={stage} />}</Chargement>
}

function Detail({ stage }) {
  const { entreprise, encadrant, etapes } = stage
  const global = etapes.length ? Math.round(etapes.reduce((s, e) => s + e.pourcentage, 0) / etapes.length) : 0

  return (
    <>
      <div className="titre-page">
        <h1>{stage.sujet}</h1>
        <Badge statut={stage.statut} libelles={STATUTS_STAGE} />
      </div>
      <p className="discret">Du {formaterDate(stage.dateDebut)} au {formaterDate(stage.dateFin)}</p>

      <section className="carte">
        <div className="titre-carte">
          <h2>Progression</h2>
          <strong>{global} %</strong>
        </div>
        <Progression valeur={global} label="Progression globale du stage" />
        <ol className="etapes">
          {etapes.map((e) => (
            <li key={e.id}>
              <span>{e.titre}</span>
              <span className="chiffre">{e.pourcentage} %</span>
              <Badge statut={e.statut} libelles={STATUTS_ETAPE} />
            </li>
          ))}
        </ol>
        <Link className="bouton" to="/avancement">Déclarer mon avancement</Link>
      </section>

      <div className="deux-colonnes">
        <section className="carte">
          <h2>Entreprise d’accueil</h2>
          <p><strong>{entreprise.raisonSociale}</strong></p>
          {entreprise.secteur && <p>{entreprise.secteur}</p>}
          {entreprise.adresse && <p>{entreprise.adresse}</p>}
          {entreprise.emailContact && <p><a href={`mailto:${entreprise.emailContact}`}>{entreprise.emailContact}</a></p>}
        </section>
        <section className="carte">
          <h2>Enseignant encadrant</h2>
          {encadrant ? (
            <>
              <p><strong>{encadrant.prenom} {encadrant.nom}</strong></p>
              <p>{encadrant.specialite}, {encadrant.departement}</p>
              <p><a href={`mailto:${encadrant.email}`}>{encadrant.email}</a></p>
            </>
          ) : <p className="discret">Aucun enseignant n’est encore affecté.</p>}
        </section>
      </div>
    </>
  )
}
