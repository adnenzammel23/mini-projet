import { useState } from 'react'
import { api } from '../api.js'
import { Badge, Champ, Chargement, Progression } from '../composants.jsx'
import { IconeAvancement, IconeCheck } from '../icons.jsx'
import { formaterDate, STATUTS_ETAPE } from '../libelles.js'
import { useChargement } from '../useChargement.js'

const PALIERS = [0, 25, 50, 75, 100]

export default function Avancement() {
  const etat = useChargement(api.monStage)
  return (
    <>
      <div className="entete-page">
        <div className="entete-page-texte">
          <span className="sur-titre">Suivi des jalons</span>
          <h1>Avancement</h1>
          <p>À 100 %, l’étape est automatiquement soumise à votre encadrant pour validation.</p>
        </div>
      </div>

      <Chargement etat={etat}>
        {(stage) => (
          <div className="liste">
            {stage.etapes.map((etape) => (
              <Etape key={etape.id} initiale={etape} />
            ))}
          </div>
        )}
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
      <div className="carte-entete">
        <div className="carte-titre-icone">
          <span className={`etape-numero ${etape.statut}`} aria-hidden="true">
            {etape.statut === 'VALIDEE' ? <IconeCheck width={15} height={15} /> : etape.ordre}
          </span>
          <h2>{etape.titre}</h2>
        </div>
        <Badge statut={etape.statut} libelles={STATUTS_ETAPE} />
      </div>

      <div className="ligne-progression">
        <Progression valeur={etape.pourcentage} label={`Progression : ${etape.titre}`} />
        <span className="chiffre" style={{ fontWeight: 700, minWidth: '3.2rem', textAlign: 'right' }}>
          {etape.pourcentage} %
        </span>
      </div>

      {!ouverte && (
        <>
          {etape.commentaire && (
            <div className="compte-rendu-boite" style={{ marginBottom: '0.85rem' }}>
              <strong>Dernier commentaire</strong>
              <p className="texte-libre">{etape.commentaire}</p>
            </div>
          )}
          {etape.dateValidation && (
            <p className="discret" style={{ marginBottom: '0.65rem' }}>
              Validée le {formaterDate(etape.dateValidation)}
            </p>
          )}
          {message && (
            <p className="succes" role="status" style={{ marginBottom: '0.75rem' }}>
              <IconeCheck width={16} height={16} />
              {message}
            </p>
          )}
          {etape.statut !== 'VALIDEE' && (
            <button
              type="button"
              className="secondaire"
              aria-label={`Mettre à jour : ${etape.titre}`}
              onClick={() => { setMessage(null); setOuverte(true) }}
            >
              <IconeAvancement width={16} height={16} />
              Mettre à jour l’avancement
            </button>
          )}
        </>
      )}

      {ouverte && (
        <form onSubmit={envoyer} style={{ marginTop: '1rem', paddingTop: '1rem', borderTop: '1px solid var(--bord)' }}>
          <Champ
            id={`${id}-pct`}
            label={`Avancement déclaré : ${pourcentage} %`}
            erreur={erreur?.erreurs?.pourcentage}
          >
            <input
              id={`${id}-pct`}
              type="range"
              min="0"
              max="100"
              step="5"
              value={pourcentage}
              onChange={(e) => setPourcentage(Number(e.target.value))}
            />
            <div className="pilules-pourcent">
              {PALIERS.map((p) => (
                <button
                  key={p}
                  type="button"
                  className={`pilule-pct ${pourcentage === p ? 'actif' : ''}`}
                  onClick={() => setPourcentage(p)}
                >
                  {p} %
                </button>
              ))}
            </div>
          </Champ>

          <Champ
            id={`${id}-com`}
            label={`Commentaire (facultatif · ${commentaire.length}/2000)`}
            erreur={erreur?.erreurs?.commentaire}
          >
            <textarea
              id={`${id}-com`}
              rows="3"
              maxLength="2000"
              placeholder="Décrivez brièvement le travail accompli ou les blocages éventuels…"
              value={commentaire}
              onChange={(e) => setCommentaire(e.target.value)}
            />
          </Champ>

          {erreur && <p className="erreur-champ" role="alert">{erreur.message}</p>}
          <div className="actions" style={{ marginTop: '1rem' }}>
            <button type="submit" className={pourcentage === 100 ? 'or' : ''} disabled={envoi}>
              {pourcentage === 100 ? 'Soumettre à l’encadrant' : 'Enregistrer'}
            </button>
            <button type="button" className="secondaire" onClick={annuler}>Annuler</button>
          </div>
        </form>
      )}
    </section>
  )
}
