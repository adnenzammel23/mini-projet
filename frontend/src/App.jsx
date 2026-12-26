import { useEffect, useState } from 'react'
import { Navigate, NavLink, Route, Routes } from 'react-router-dom'
import { api, surDeconnexion } from './api.js'
import Connexion from './pages/Connexion.jsx'
import MonStage from './pages/MonStage.jsx'
import Avancement from './pages/Avancement.jsx'
import Livrables from './pages/Livrables.jsx'
import Observations from './pages/Observations.jsx'
import Reunions from './pages/Reunions.jsx'
import TableauDeBord from './pages/TableauDeBord.jsx'
import Stages from './pages/Stages.jsx'

const PAGES = {
  ETUDIANT: [
    { chemin: '/', titre: 'Mon stage', page: <MonStage /> },
    { chemin: '/avancement', titre: 'Avancement', page: <Avancement /> },
    { chemin: '/livrables', titre: 'Livrables', page: <Livrables /> },
    { chemin: '/observations', titre: 'Observations', page: <Observations /> },
    { chemin: '/reunions', titre: 'Réunions', page: <Reunions /> },
  ],
  ADMIN: [
    { chemin: '/', titre: 'Tableau de bord', page: <TableauDeBord /> },
    { chemin: '/stages', titre: 'Stages', page: <Stages /> },
  ],
  ENSEIGNANT: [{ chemin: '/', titre: 'Accueil', page: <AccueilEnseignant /> }],
}

export default function App() {
  const [utilisateur, setUtilisateur] = useState(undefined) // undefined : pas encore vérifié
  const [panne, setPanne] = useState(null)

  useEffect(() => {
    surDeconnexion(() => setUtilisateur(null))
    api.moi().then(setUtilisateur, (e) => { if (e.statut !== 401) setPanne(e.message) })
  }, [])

  async function deconnecter() {
    try {
      await api.deconnexion()
      setUtilisateur(null)
    } catch (e) {
      setPanne(e.message)
    }
  }

  if (panne) {
    return (
      <main className="page">
        <div className="alerte" role="alert">
          <span>{panne}</span>
          <button type="button" className="secondaire" onClick={() => window.location.reload()}>Réessayer</button>
        </div>
      </main>
    )
  }
  if (utilisateur === undefined) return <p className="attente page" role="status">Chargement…</p>
  if (utilisateur === null) return <Connexion quandConnecte={setUtilisateur} />

  const pages = PAGES[utilisateur.role]
  return (
    <>
      <header className="entete">
        <div className="entete-interieur">
          <strong className="marque">Gestion des stages</strong>
          <nav aria-label="Navigation principale">
            {pages.map((p) => <NavLink key={p.chemin} to={p.chemin} end>{p.titre}</NavLink>)}
          </nav>
          <div className="compte">
            <span>{utilisateur.prenom} {utilisateur.nom}</span>
            <button type="button" className="secondaire" onClick={deconnecter}>Se déconnecter</button>
          </div>
        </div>
      </header>
      <main className="page">
        <Routes>
          {pages.map((p) => <Route key={p.chemin} path={p.chemin} element={p.page} />)}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  )
}

function AccueilEnseignant() {
  return (
    <>
      <h1>Espace enseignant</h1>
      <p>Le suivi de vos étudiants se fait dans l’interface web.</p>
      <p><a className="bouton" href="/enseignant/etudiants">Voir mes étudiants</a></p>
    </>
  )
}
