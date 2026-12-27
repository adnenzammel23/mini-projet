import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { AnneauProgression, Badge, Chargement, initiales, Progression } from '../composants.jsx'
import {
  IconeAvancement,
  IconeCartePin,
  IconeCheck,
  IconeEncadrant,
  IconeEntreprise,
  IconeMail,
  IconeReunions,
} from '../icons.jsx'
import { formaterDate, STATUTS_ETAPE, STATUTS_STAGE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function MonStage() {
  const etat = useChargement(api.monStage)
  return <Chargement etat={etat}>{(stage) => <Detail stage={stage} />}</Chargement>
}

function Detail({ stage }) {
  const { entreprise, encadrant, etapes } = stage
  const global = etapes.length
    ? Math.round(etapes.reduce((s, e) => s + e.pourcentage, 0) / etapes.length)
    : 0
  const validees = etapes.filter((e) => e.statut === 'VALIDEE').length

  return (
    <div className="grille-bento">
      <section className="hero-stage col-12">
        <div className="hero-stage-info">
          <Badge statut={stage.statut} libelles={STATUTS_STAGE} />
          <h1>{stage.sujet}</h1>
          <div className="hero-meta">
            <span className="hero-meta-item">
              <IconeReunions />
              Du {formaterDate(stage.dateDebut)} au {formaterDate(stage.dateFin)}
            </span>
            <span className="hero-meta-item">
              <IconeEntreprise />
              {entreprise.raisonSociale}
            </span>
          </div>
          <div className="actions">
            <Link className="bouton or" to="/avancement">
              <IconeAvancement />
              Déclarer mon avancement
            </Link>
            <Link className="bouton secondaire" to="/livrables">
              Déposer un livrable
            </Link>
          </div>
        </div>

        <div className="hero-progression-anneau">
          <AnneauProgression valeur={global} />
          <div className="anneau-texte">
            <strong className="chiffre">{global} %</strong>
            <span>{validees} / {etapes.length} étapes validées</span>
          </div>
        </div>
      </section>

      <section className="carte col-12">
        <div className="carte-entete">
          <div className="carte-titre-icone">
            <span className="icone-pastille"><IconeAvancement /></span>
            <div>
              <h2>Feuille de route du stage</h2>
              <p className="discret">Progression détaillée par jalon</p>
            </div>
          </div>
          <span className="chiffre" style={{ fontWeight: 700, fontSize: '1.05rem' }}>{global} %</span>
        </div>

        <ol className="etapes-timeline">
          {etapes.map((e, idx) => (
            <li className="etape-item" key={e.id}>
              <span className={`etape-numero ${e.statut}`} aria-hidden="true">
                {e.statut === 'VALIDEE' ? <IconeCheck width={15} height={15} /> : (e.ordre ?? idx + 1)}
              </span>
              <div>
                <strong style={{ fontSize: '0.95rem' }}>{e.titre}</strong>
                {e.commentaire && <p className="discret" style={{ marginTop: '0.15rem' }}>{e.commentaire}</p>}
              </div>
              <div className="etape-mini-barre">
                <Progression valeur={e.pourcentage} label={`Progression : ${e.titre}`} />
                <span className="chiffre" style={{ fontSize: '0.82rem', minWidth: '2.6rem', textAlign: 'right' }}>
                  {e.pourcentage}%
                </span>
              </div>
              <Badge statut={e.statut} libelles={STATUTS_ETAPE} />
            </li>
          ))}
        </ol>
      </section>

      <section className="carte col-6">
        <div className="carte-entete">
          <div className="carte-titre-icone">
            <span className="icone-pastille or"><IconeEntreprise /></span>
            <h2>Entreprise d’accueil</h2>
          </div>
        </div>
        <p style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.35rem' }}>
          {entreprise.raisonSociale}
        </p>
        {entreprise.secteur && (
          <p className="discret" style={{ marginBottom: '0.5rem' }}>{entreprise.secteur}</p>
        )}
        {entreprise.adresse && (
          <p className="hero-meta-item discret" style={{ marginBottom: '0.65rem' }}>
            <IconeCartePin width={15} height={15} />
            {entreprise.adresse}
          </p>
        )}
        {entreprise.emailContact && (
          <div style={{ marginTop: '0.85rem' }}>
            <a className="bouton secondaire" href={`mailto:${entreprise.emailContact}`}>
              <IconeMail width={15} height={15} />
              {entreprise.emailContact}
            </a>
          </div>
        )}
      </section>

      <section className="carte col-6">
        <div className="carte-entete">
          <div className="carte-titre-icone">
            <span className="icone-pastille vert"><IconeEncadrant /></span>
            <h2>Enseignant encadrant</h2>
          </div>
        </div>
        {encadrant ? (
          <>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem', marginBottom: '0.75rem' }}>
              <span className="avatar" style={{ width: 44, height: 44, fontSize: '0.95rem' }}>
                {initiales(`${encadrant.prenom} ${encadrant.nom}`)}
              </span>
              <div>
                <p style={{ fontSize: '1.05rem', fontWeight: 700, margin: 0 }}>
                  {encadrant.prenom} {encadrant.nom}
                </p>
                <p className="discret" style={{ margin: 0 }}>
                  {encadrant.specialite} · {encadrant.departement}
                </p>
              </div>
            </div>
            <div style={{ marginTop: '0.9rem' }}>
              <a className="bouton secondaire" href={`mailto:${encadrant.email}`}>
                <IconeMail width={15} height={15} />
                {encadrant.email}
              </a>
            </div>
          </>
        ) : (
          <p className="discret">Aucun enseignant encadrant n’est encore affecté à ce stage.</p>
        )}
      </section>
    </div>
  )
}
