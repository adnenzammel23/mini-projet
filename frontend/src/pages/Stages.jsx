import { useCallback, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import { Badge, Chargement, initiales, Vide } from '../composants.jsx'
import { IconeRecherche } from '../icons.jsx'
import { formaterDate, STATUTS_STAGE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Stages() {
  const [parametres, setParametres] = useSearchParams()
  const [recherche, setRecherche] = useState('')
  const demande = parametres.get('statut')
  const statut = Object.hasOwn(STATUTS_STAGE, demande ?? '') ? demande : ''
  const etat = useChargement(useCallback(() => api.stages(statut), [statut]))

  const filtreTexte = recherche.trim().toLowerCase()
  const stagesFiltres = useMemo(() => {
    if (!etat.donnees) return []
    if (!filtreTexte) return etat.donnees
    return etat.donnees.filter((s) =>
      [s.etudiant, s.sujet, s.entreprise, s.encadrant]
        .filter(Boolean)
        .some((champ) => champ.toLowerCase().includes(filtreTexte)),
    )
  }, [etat.donnees, filtreTexte])

  return (
    <>
      <div className="entete-page">
        <div className="entete-page-texte">
          <span className="sur-titre">Annuaire & Suivi</span>
          <h1>Stages</h1>
          <p>Consultez et filtrez l’ensemble des stages enregistrés à l’institut.</p>
        </div>
      </div>

      <div className="barre-outils">
        <div className="champ-recherche">
          <IconeRecherche width={16} height={16} />
          <input
            type="search"
            aria-label="Rechercher un stage"
            placeholder="Rechercher étudiant, sujet, entreprise…"
            value={recherche}
            onChange={(e) => setRecherche(e.target.value)}
          />
        </div>

        <div className="pilules-filtre" role="group" aria-label="Filtrer par statut">
          <button
            type="button"
            className={`pilule-filtre ${statut === '' ? 'actif' : ''}`}
            onClick={() => setParametres({})}
          >
            Tous
          </button>
          {Object.entries(STATUTS_STAGE).map(([valeur, libelle]) => (
            <button
              key={valeur}
              type="button"
              className={`pilule-filtre ${statut === valeur ? 'actif' : ''}`}
              onClick={() => setParametres({ statut: valeur })}
            >
              {libelle}
            </button>
          ))}
        </div>
      </div>

      <Chargement etat={etat}>
        {() =>
          stagesFiltres.length === 0 ? (
            <Vide titre="Aucun stage trouvé">
              Essayez de modifier vos filtres ou votre recherche.
            </Vide>
          ) : (
            <div className="carte tableau-carte">
              <div className="tableau-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Étudiant</th>
                      <th>Sujet</th>
                      <th>Entreprise</th>
                      <th>Encadrant</th>
                      <th>Période</th>
                      <th>Statut</th>
                    </tr>
                  </thead>
                  <tbody>
                    {stagesFiltres.map((s) => (
                      <tr key={s.id}>
                        <td>
                          <div className="cellule-etudiant">
                            <span className="avatar-sm" aria-hidden="true">{initiales(s.etudiant)}</span>
                            <span>{s.etudiant}</span>
                          </div>
                        </td>
                        <td style={{ fontWeight: 500, maxWidth: '280px' }}>{s.sujet}</td>
                        <td>{s.entreprise}</td>
                        <td>{s.encadrant ?? <span className="discret">Non affecté</span>}</td>
                        <td className="chiffre" style={{ fontSize: '0.84rem', whiteSpace: 'nowrap' }}>
                          {formaterDate(s.dateDebut)} → {formaterDate(s.dateFin)}
                        </td>
                        <td>
                          <Badge statut={s.statut} libelles={STATUTS_STAGE} />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )
        }
      </Chargement>
    </>
  )
}
