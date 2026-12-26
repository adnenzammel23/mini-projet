import { useState } from 'react'
import { api } from '../api.js'
import { Champ, Chargement, Vide } from '../composants.jsx'
import { formaterDate } from '../libelles.js'
import { useChargement } from '../useChargement.js'

export default function Livrables() {
  const etat = useChargement(api.livrables)
  return (
    <>
      <h1>Livrables</h1>
      <Chargement etat={etat}>
        {(livrables) => (
          <>
            <Depot quandDepose={etat.recharger} />
            {livrables.length === 0
              ? <Vide titre="Aucun livrable déposé">Ajoutez le lien de votre premier document ci-dessus.</Vide>
              : <ul className="liste">{livrables.map((l) => <Livrable key={l.id} livrable={l} quandRetire={etat.recharger} />)}</ul>}
          </>
        )}
      </Chargement>
    </>
  )
}

function Depot({ quandDepose }) {
  const [titre, setTitre] = useState('')
  const [url, setUrl] = useState('')
  const [erreur, setErreur] = useState(null)
  const [envoi, setEnvoi] = useState(false)

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setEnvoi(true)
    try {
      await api.deposerLivrable(titre, url.trim())
      setTitre('')
      setUrl('')
      quandDepose()
    } catch (e) {
      setErreur(e)
    } finally {
      setEnvoi(false)
    }
  }

  const champsInvalides = erreur && Object.keys(erreur.erreurs).length > 0
  return (
    <form className="carte" onSubmit={envoyer} noValidate>
      <h2>Déposer un livrable</h2>
      <div className="deux-colonnes">
        <Champ id="titre" label="Titre" erreur={erreur?.erreurs.titre}>
          <input id="titre" maxLength="180" value={titre} onChange={(e) => setTitre(e.target.value)} />
        </Champ>
        <Champ id="url" label="Lien vers le document" erreur={erreur?.erreurs.url}>
          <input id="url" type="url" placeholder="https://" value={url} onChange={(e) => setUrl(e.target.value)} />
        </Champ>
      </div>
      {erreur && !champsInvalides && <p className="erreur-champ" role="alert">{erreur.message}</p>}
      <button type="submit" disabled={envoi}>Déposer</button>
    </form>
  )
}

function Livrable({ livrable, quandRetire }) {
  const [confirmer, setConfirmer] = useState(false)
  const [erreur, setErreur] = useState(null)

  async function retirer() {
    try {
      await api.supprimerLivrable(livrable.id)
      quandRetire()
    } catch (e) {
      setErreur(e.message)
      setConfirmer(false)
    }
  }

  return (
    <li className="carte ligne">
      <div>
        <a href={livrable.url} target="_blank" rel="noopener noreferrer"><strong>{livrable.titre}</strong></a>
        <p className="discret">Déposé le {formaterDate(livrable.dateDepot)}</p>
        {erreur && <p className="erreur-champ" role="alert">{erreur}</p>}
      </div>
      {confirmer ? (
        <div className="actions">
          <button type="button" className="danger" onClick={retirer}>Confirmer le retrait</button>
          <button type="button" className="secondaire" onClick={() => setConfirmer(false)}>Annuler</button>
        </div>
      ) : (
        <button type="button" className="secondaire" aria-label={`Retirer ${livrable.titre}`}
          onClick={() => setConfirmer(true)}>Retirer</button>
      )}
    </li>
  )
}
