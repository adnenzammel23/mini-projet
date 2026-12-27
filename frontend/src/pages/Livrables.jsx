import { useState } from 'react'
import { api } from '../api.js'
import { Champ, Chargement, Vide } from '../composants.jsx'
import { IconeLienExterne, IconeLivrables, IconePlus, IconePoubelle } from '../icons.jsx'
import { formaterDate } from '../libelles.js'
import { useChargement } from '../useChargement.js'

function extraireDomaine(url) {
  try {
    return new URL(url).hostname.replace(/^www\./, '')
  } catch {
    return null
  }
}

export default function Livrables() {
  const etat = useChargement(api.livrables)
  return (
    <>
      <div className="entete-page">
        <div className="entete-page-texte">
          <span className="sur-titre">Documents & Rendus</span>
          <h1>Livrables</h1>
          <p>Centralisez les liens vers vos rapports, dépôts de code et présentations.</p>
        </div>
      </div>

      <Chargement etat={etat}>
        {(livrables) => (
          <>
            <Depot quandDepose={etat.recharger} />
            <div style={{ marginTop: '1.25rem' }}>
              {livrables.length === 0 ? (
                <Vide titre="Aucun livrable déposé">
                  Ajoutez le lien de votre premier document dans le formulaire ci-dessus.
                </Vide>
              ) : (
                <ul className="liste">
                  {livrables.map((l) => (
                    <Livrable key={l.id} livrable={l} quandRetire={etat.recharger} />
                  ))}
                </ul>
              )}
            </div>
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

  const champsInvalides = erreur && Object.keys(erreur.erreurs ?? {}).length > 0
  return (
    <form className="carte" onSubmit={envoyer} noValidate>
      <div className="carte-entete">
        <div className="carte-titre-icone">
          <span className="icone-pastille or"><IconePlus /></span>
          <h2>Déposer un nouveau livrable</h2>
        </div>
      </div>
      <div className="deux-colonnes" style={{ marginTop: 0 }}>
        <Champ id="titre" label="Titre du document" erreur={erreur?.erreurs?.titre}>
          <input
            id="titre"
            maxLength="180"
            placeholder="Ex. Rapport intermédiaire, Dépôt GitHub…"
            value={titre}
            onChange={(e) => setTitre(e.target.value)}
          />
        </Champ>
        <Champ id="url" label="Lien vers le document (URL)" erreur={erreur?.erreurs?.url}>
          <input
            id="url"
            type="url"
            placeholder="https://…"
            value={url}
            onChange={(e) => setUrl(e.target.value)}
          />
        </Champ>
      </div>
      {erreur && !champsInvalides && <p className="erreur-champ" role="alert">{erreur.message}</p>}
      <div className="actions" style={{ marginTop: '0.5rem' }}>
        <button type="submit" className="or" disabled={envoi}>
          <IconePlus width={16} height={16} />
          {envoi ? 'Dépôt en cours…' : 'Déposer le livrable'}
        </button>
      </div>
    </form>
  )
}

function Livrable({ livrable, quandRetire }) {
  const [confirmer, setConfirmer] = useState(false)
  const [erreur, setErreur] = useState(null)
  const domaine = extraireDomaine(livrable.url)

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
    <li className="carte">
      <div className="ligne-livrable">
        <div className="livrable-info">
          <span className="icone-pastille"><IconeLivrables /></span>
          <div style={{ minWidth: 0 }}>
            <div style={{ display: 'flex', alignItems: 'center', flexWrap: 'wrap', gap: '0.35rem' }}>
              <a
                href={livrable.url}
                target="_blank"
                rel="noopener noreferrer"
                style={{ fontWeight: 700, fontSize: '0.98rem', display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
              >
                {livrable.titre}
                <IconeLienExterne width={14} height={14} />
              </a>
              {domaine && <span className="domaine-badge">{domaine}</span>}
            </div>
            <p className="discret">Déposé le {formaterDate(livrable.dateDepot)}</p>
            {erreur && <p className="erreur-champ" role="alert">{erreur}</p>}
          </div>
        </div>

        {confirmer ? (
          <div className="actions">
            <button type="button" className="danger" onClick={retirer}>Confirmer le retrait</button>
            <button type="button" className="secondaire" onClick={() => setConfirmer(false)}>Annuler</button>
          </div>
        ) : (
          <button
            type="button"
            className="secondaire"
            aria-label={`Retirer ${livrable.titre}`}
            onClick={() => setConfirmer(true)}
          >
            <IconePoubelle width={15} height={15} />
            Retirer
          </button>
        )}
      </div>
    </li>
  )
}
