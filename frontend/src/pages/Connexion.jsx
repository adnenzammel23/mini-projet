import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { Champ } from '../composants.jsx'
import { IconeCheck, IconeOeil, IconeVideo } from '../icons.jsx'

export default function Connexion({ quandConnecte }) {
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [voirMdp, setVoirMdp] = useState(false)
  const [erreur, setErreur] = useState(null)
  const [envoi, setEnvoi] = useState(false)
  const naviguer = useNavigate()

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setEnvoi(true)
    try {
      await api.connexion(email.trim(), motDePasse)
      const utilisateur = await api.moi()
      naviguer('/', { replace: true })
      quandConnecte(utilisateur)
    } catch (e) {
      setErreur(e.message)
      setEnvoi(false)
    }
  }

  return (
    <main className="connexion-page">
      <section className="connexion-vitrine" aria-hidden="true">
        <div className="marque">
          <span className="marque-sceau">IIT</span>
          <span className="marque-texte">
            <strong>INSTITUT INTERNATIONAL</strong>
            <small>DE TECHNOLOGIE · SFAX</small>
          </span>
        </div>

        <div className="connexion-vitrine-contenu">
          <span className="sur-titre" style={{ color: '#facc15' }}>Plateforme Académique</span>
          <h2>Pilotez votre parcours de stage avec clarté.</h2>
          <p>
            Un espace unifié pour suivre vos jalons, déposer vos livrables, consulter les recommandations de votre encadrant et préparer vos réunions.
          </p>
          <ul className="connexion-points">
            <li><IconeCheck /> Suivi en temps réel des 5 étapes du stage</li>
            <li><IconeCheck /> Dépôt centralisé des livrables et rapports</li>
            <li><IconeCheck /> Tableau de bord analytique pour l’administration</li>
          </ul>
        </div>

        <p className="discret" style={{ color: '#94a3b8', position: 'relative', zIndex: 1 }}>
          IIT Sfax · Année universitaire 2026–2027
        </p>
      </section>

      <section className="connexion-formulaire-zone">
        <form className="connexion-carte" onSubmit={envoyer}>
          <span className="sur-titre">Espace Stages</span>
          <h1>Connexion</h1>
          <p className="discret" style={{ marginBottom: '1.25rem' }}>
            Identifiez-vous avec votre compte de l’institut.
          </p>

          <Champ id="email" label="Adresse email">
            <input
              id="email"
              type="email"
              autoComplete="username"
              placeholder="prenom.nom@iit.tn"
              required
              autoFocus
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </Champ>

          <Champ id="mdp" label="Mot de passe">
            <div className="champ-mdp-boite">
              <input
                id="mdp"
                type={voirMdp ? 'text' : 'password'}
                autoComplete="current-password"
                required
                value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)}
              />
              <button
                type="button"
                className="btn-oeil"
                onClick={() => setVoirMdp((v) => !v)}
                aria-label={voirMdp ? 'Masquer le mot de passe' : 'Afficher le mot de passe'}
              >
                <IconeOeil ouvert={voirMdp} />
              </button>
            </div>
          </Champ>

          {erreur && <p className="erreur-champ" role="alert">{erreur}</p>}
          <button type="submit" className="or" disabled={envoi}>
            {envoi ? 'Connexion en cours…' : 'Se connecter'}
          </button>

          <div style={{ marginTop: '1.15rem', paddingTop: '1rem', borderTop: '1px solid var(--bord)', textAlign: 'center' }}>
            <Link className="bouton secondaire" to="/espace-reunion" style={{ width: '100%' }}>
              <IconeVideo width={16} height={16} />
              Essayer l’espace réunion (Démo)
            </Link>
          </div>
        </form>
      </section>
    </main>
  )
}
