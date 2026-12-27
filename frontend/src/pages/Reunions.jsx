import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { Badge, Chargement, Vide } from '../composants.jsx'
import { IconeCartePin, IconeVideo } from '../icons.jsx'
import { formaterDateHeure, STATUTS_REUNION } from '../libelles.js'
import { useChargement } from '../useChargement.js'

const moisCourt = new Intl.DateTimeFormat('fr-FR', { month: 'short' })

function extraireJourMois(texte) {
  const d = new Date(texte.includes('T') ? texte : `${texte}T00:00:00`)
  return {
    jour: String(d.getDate()).padStart(2, '0'),
    mois: moisCourt.format(d).replace('.', ''),
  }
}

export default function Reunions() {
  const etat = useChargement(api.reunions)
  return (
    <>
      <div className="entete-page">
        <div className="entete-page-texte">
          <span className="sur-titre">Calendrier d’encadrement</span>
          <h1>Réunions de suivi</h1>
          <p>Retrouvez vos prochains rendez-vous et les comptes rendus des séances passées.</p>
        </div>
        <Link className="bouton or" to="/espace-reunion">
          <IconeVideo width={16} height={16} />
          Ouvrir l’espace réunion (Démo)
        </Link>
      </div>

      <Chargement etat={etat}>
        {(reunions) =>
          reunions.length === 0 ? (
            <Vide titre="Aucune réunion planifiée">
              Votre encadrant ajoutera ici les prochaines dates de suivi.
            </Vide>
          ) : (
            <ul className="liste">
              {reunions.map((r) => {
                const { jour, mois } = extraireJourMois(r.dateHeure)
                return (
                  <li className="carte carte-reunion" key={r.id}>
                    <div className="bloc-date" aria-hidden="true">
                      <div className="bloc-date-mois">{mois}</div>
                      <div className="bloc-date-jour">{jour}</div>
                    </div>
                    <div style={{ flex: 1, minWidth: 0 }}>
                      <div className="carte-entete" style={{ marginBottom: '0.5rem' }}>
                        <h2 style={{ textTransform: 'capitalize' }}>{formaterDateHeure(r.dateHeure)}</h2>
                        <Badge statut={r.statut} libelles={STATUTS_REUNION} />
                      </div>
                      {r.lieuOuLien && (
                        <div className="actions" style={{ marginTop: '0.5rem' }}>
                          <Lieu texte={r.lieuOuLien} />
                          <Link
                            className="bouton"
                            to="/espace-reunion"
                            state={{ reunion: { ...r, titre: `Suivi du ${formaterDateHeure(r.dateHeure)}` } }}
                          >
                            <IconeVideo width={15} height={15} />
                            Rejoindre la salle
                          </Link>
                        </div>
                      )}
                      {r.compteRendu && (
                        <div className="compte-rendu-boite">
                          <strong>Compte rendu</strong>
                          <p className="texte-libre">{r.compteRendu}</p>
                        </div>
                      )}
                    </div>
                  </li>
                )
              })}
            </ul>
          )
        }
      </Chargement>
    </>
  )
}

function Lieu({ texte }) {
  return /^https?:\/\//.test(texte) ? (
    <a className="bouton secondaire" href={texte} target="_blank" rel="noopener noreferrer">
      <IconeVideo width={15} height={15} />
      Rejoindre la visioconférence
    </a>
  ) : (
    <span className="discret" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.4rem' }}>
      <IconeCartePin width={15} height={15} />
      {texte}
    </span>
  )
}
