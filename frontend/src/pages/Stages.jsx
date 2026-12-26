import { useCallback } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import { Badge, Chargement, Vide } from '../composants.jsx'
import { formaterDate, STATUTS_STAGE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Stages() {
  const [parametres, setParametres] = useSearchParams()
  const demande = parametres.get('statut')
  const statut = Object.hasOwn(STATUTS_STAGE, demande ?? '') ? demande : ''
  const etat = useChargement(useCallback(() => api.stages(statut), [statut]))

  return (
    <>
      <div className="titre-page">
        <h1>Stages</h1>
        <div className="filtre">
          <label htmlFor="statut">Statut</label>
          <select id="statut" value={statut}
            onChange={(e) => setParametres(e.target.value ? { statut: e.target.value } : {})}>
            <option value="">Tous</option>
            {Object.entries(STATUTS_STAGE).map(([valeur, libelle]) => <option key={valeur} value={valeur}>{libelle}</option>)}
          </select>
        </div>
      </div>
      <Chargement etat={etat}>
        {(stages) => stages.length === 0 ? <Vide titre="Aucun stage avec ce statut" /> : (
          <div className="carte tableau">
            <table>
              <thead><tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Encadrant</th><th>Période</th><th>Statut</th></tr></thead>
              <tbody>
                {stages.map((s) => (
                  <tr key={s.id}>
                    <td>{s.etudiant}</td>
                    <td>{s.sujet}</td>
                    <td>{s.entreprise}</td>
                    <td>{s.encadrant ?? <span className="discret">Non affecté</span>}</td>
                    <td>{formaterDate(s.dateDebut)} au {formaterDate(s.dateFin)}</td>
                    <td><Badge statut={s.statut} libelles={STATUTS_STAGE} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Chargement>
    </>
  )
}
