import { useState } from 'react'
import { api } from '../api.js'
import { Badge, Champ, Chargement, Progression } from '../composants.jsx'
import { formaterDate, STATUTS_ETAPE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Avancement() {
  const etat = useChargement(api.monStage)
  return (
    <>
      <h1>Avancement</h1>
      <p className="discret">À 100 %, l’étape est soumise à votre encadrant, qui la valide ou vous la renvoie.</p>
      <Chargement etat={etat}>
        {(stage) => stage.etapes.map((etape) => <Etape key={etape.id} initiale={etape} />)}
      </Chargement>
    </>
  )
}

function Etape({ initiale }) {
  const [etape, setEtape] = useState(initiale)
  const [pourcentage, setPourcentage] = useState(initiale.pourcentage)
  const [commentaire, setCommentaire] = useState(initiale.commentaire ?? '')
  const [ouverte, setOuverte] = useState(false)
  const [message, setMessage] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [envoi, setEnvoi] = useState(false)
  const id = `etape-${etape.id}`

  function annuler() {
    setPourcentage(etape.pourcentage)
    setCommentaire(etape.commentaire ?? '')
    setErreur(null)
    setOuverte(false)
  }

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setEnvoi(true)
    try {
      const maj = await api.declarerAvancement(etape.id, pourcentage, commentaire.trim() || null)
      setEtape(maj)
      setMessage(maj.statut === 'SOUMISE' ? 'Étape soumise à votre encadrant.' : 'Avancement enregistré.')
      setOuverte(false)
    } catch (e) {
      setErreur(e)
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <section className="carte">
      <div className="titre-carte">
        <h2>{etape.ordre}. {etape.titre}</h2>
        <Badge statut={etape.statut} libelles={STATUTS_ETAPE} />
      </div>
      <div className="ligne-progression">
        <Progression valeur={etape.pourcentage} label={`Progression : ${etape.titre}`} />
        <span className="chiffre">{etape.pourcentage} %</span>
      </div>

      {!ouverte && (
        <>
          {etape.commentaire && <p className="texte-libre">{etape.commentaire}</p>}
          {etape.dateValidation && <p className="discret">Validée le {formaterDate(etape.dateValidation)}</p>}
          <p className="succes" role="status">{message}</p>
          {etape.statut !== 'VALIDEE' && (
            <button type="button" className="secondaire" aria-label={`Mettre à jour : ${etape.titre}`}
              onClick={() => { setMessage(null); setOuverte(true) }}>Mettre à jour</button>
          )}
        </>
      )}

      {ouverte && (
        <form onSubmit={envoyer}>
          <Champ id={`${id}-pct`} label={`Avancement : ${pourcentage} %`} erreur={erreur?.erreurs.pourcentage}>
            <input id={`${id}-pct`} type="range" min="0" max="100" step="5" value={pourcentage}
              onChange={(e) => setPourcentage(Number(e.target.value))} />
          </Champ>
          <Champ id={`${id}-com`} label="Commentaire (facultatif)" erreur={erreur?.erreurs.commentaire}>
            <textarea id={`${id}-com`} rows="3" maxLength="2000" value={commentaire}
              onChange={(e) => setCommentaire(e.target.value)} />
          </Champ>
          {erreur && <p className="erreur-champ" role="alert">{erreur.message}</p>}
          <div className="actions">
            <button type="submit" disabled={envoi}>
              {pourcentage === 100 ? 'Soumettre à l’encadrant' : 'Enregistrer'}
            </button>
            <button type="button" className="secondaire" onClick={annuler}>Annuler</button>
          </div>
        </form>
      )}
    </section>
  )
}
