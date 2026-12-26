import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { Champ } from '../composants.jsx'

export default function Connexion({ quandConnecte }) {
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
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
    <main className="connexion">
      <form className="carte" onSubmit={envoyer}>
        <h1>Gestion des stages</h1>
        <p className="discret">Connectez-vous avec votre compte de l’institut.</p>
        <Champ id="email" label="Email">
          <input id="email" type="email" autoComplete="username" required autoFocus
            value={email} onChange={(e) => setEmail(e.target.value)} />
        </Champ>
        <Champ id="mdp" label="Mot de passe">
          <input id="mdp" type="password" autoComplete="current-password" required
            value={motDePasse} onChange={(e) => setMotDePasse(e.target.value)} />
        </Champ>
        {erreur && <p className="erreur-champ" role="alert">{erreur}</p>}
        <button type="submit" disabled={envoi}>{envoi ? 'Connexion…' : 'Se connecter'}</button>
      </form>
    </main>
  )
}
