import { useEffect, useState } from 'react'
import { Navigate, NavLink, Route, Routes, useLocation } from 'react-router-dom'
import { api, surDeconnexion } from './api.js'
import { initiales } from './composants.jsx'
import {
  IconeAvancement,
  IconeDeconnexion,
  IconeFermer,
  IconeLivrables,
  IconeMenu,
  IconeObservations,
  IconeReunions,
  IconeStage,
  IconeTableauBord,
} from './icons.jsx'
import Connexion from './pages/Connexion.jsx'
import MonStage from './pages/MonStage.jsx'
import Avancement from './pages/Avancement.jsx'
import Livrables from './pages/Livrables.jsx'
import Observations from './pages/Observations.jsx'
import Reunions from './pages/Reunions.jsx'
import TableauDeBord from './pages/TableauDeBord.jsx'
import Stages from './pages/Stages.jsx'
import EspaceReunion from './pages/EspaceReunion.jsx'

const PAGES = {
  ETUDIANT: [
    { chemin: '/', titre: 'Mon stage', icone: <IconeStage />, page: <MonStage /> },
    { chemin: '/avancement', titre: 'Avancement', icone: <IconeAvancement />, page: <Avancement /> },
    { chemin: '/livrables', titre: 'Livrables', icone: <IconeLivrables />, page: <Livrables /> },
    { chemin: '/observations', titre: 'Observations', icone: <IconeObservations />, page: <Observations /> },
    { chemin: '/reunions', titre: 'Réunions', icone: <IconeReunions />, page: <Reunions /> },
    { chemin: '/espace-reunion', titre: 'Salle réunion (Démo)', icone: <IconeReunions />, page: null },
  ],
  ADMIN: [
    { chemin: '/', titre: 'Tableau de bord', icone: <IconeTableauBord />, page: <TableauDeBord /> },
    { chemin: '/stages', titre: 'Stages', icone: <IconeStage />, page: <Stages /> },
  ],
  ENSEIGNANT: [
    { chemin: '/', titre: 'Accueil', icone: <IconeStage />, page: <AccueilEnseignant /> },
  ],
}

const LIBELLES_ROLE = {
  ETUDIANT: 'Espace Étudiant',
  ADMIN: 'Administration',
  ENSEIGNANT: 'Espace Enseignant',
}

export default function App() {
  const [utilisateur, setUtilisateur] = useState(undefined) // undefined : pas encore vérifié
  const [panne, setPanne] = useState(null)
  const [menuOuvert, setMenuOuvert] = useState(false)
  const location = useLocation()

  useEffect(() => {
    surDeconnexion(() => setUtilisateur(null))
    api.moi().then(setUtilisateur, (e) => { if (e.statut !== 401) setPanne(e.message) })
  }, [])

  useEffect(() => {
    setMenuOuvert(false)
  }, [location.pathname])

  async function deconnecter() {
    try {
      await api.deconnexion()
      setUtilisateur(null)
    } catch (e) {
      setPanne(e.message)
    }
  }

  if (location.pathname === '/espace-reunion') {
    return <EspaceReunion utilisateur={utilisateur || null} />
  }

  if (panne) {
    return (
      <main className="page">
        <div className="alerte" role="alert">
          <span>{panne}</span>
          <div className="actions">
            <button type="button" className="secondaire" onClick={() => window.location.reload()}>Réessayer</button>
            <NavLink className="bouton or" to="/espace-reunion">Essayer l’espace réunion (Démo)</NavLink>
          </div>
        </div>
      </main>
    )
  }

  if (utilisateur === undefined) {
    return (
      <main className="page" role="status" aria-label="Chargement de la session">
        <div className="attente-grille">
          <div className="squelette" style={{ height: '140px' }} />
          <div className="squelette" style={{ height: '200px' }} />
        </div>
      </main>
    )
  }

  if (utilisateur === null) return <Connexion quandConnecte={setUtilisateur} />

  const pages = PAGES[utilisateur.role] ?? []
  const pageCourante = pages.find((p) => p.chemin === location.pathname) ?? pages[0]
  const nomComplet = `${utilisateur.prenom} ${utilisateur.nom}`

  return (
    <div className="shell">
      <div
        className={`voile-mobile ${menuOuvert ? 'actif' : ''}`}
        onClick={() => setMenuOuvert(false)}
        aria-hidden="true"
      />

      <aside className={`sidebar ${menuOuvert ? 'ouverte' : ''}`} aria-label="Menu latéral">
        <div className="sidebar-entete">
          <a className="marque" href="/app/" aria-label="IIT Sfax, accueil">
            <span className="marque-sceau" aria-hidden="true">IIT</span>
            <span className="marque-texte">
              <strong>INSTITUT INTERNATIONAL</strong>
              <small>DE TECHNOLOGIE · SFAX</small>
            </span>
          </a>
          <div className="role-pilule">
            <span className="role-pilule-point" aria-hidden="true" />
            {LIBELLES_ROLE[utilisateur.role] ?? utilisateur.role}
          </div>
        </div>

        <nav className="sidebar-nav" aria-label="Navigation principale">
          <span className="sidebar-section-titre">Navigation</span>
          {pages.map((p) => (
            <NavLink key={p.chemin} to={p.chemin} end>
              {p.icone}
              <span>{p.titre}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-pied">
          <div className="utilisateur-carte">
            <span className="avatar" aria-hidden="true">{initiales(nomComplet)}</span>
            <div className="utilisateur-info">
              <strong>{nomComplet}</strong>
              <span>{utilisateur.email ?? LIBELLES_ROLE[utilisateur.role]}</span>
            </div>
          </div>
          <button type="button" className="btn-deconnexion" onClick={deconnecter}>
            <IconeDeconnexion />
            <span>Déconnexion</span>
          </button>
        </div>
      </aside>

      <div className="zone-principale">
        <header className="topbar">
          <div className="topbar-gauche">
            <button
              type="button"
              className="btn-menu-mobile"
              onClick={() => setMenuOuvert((o) => !o)}
              aria-label={menuOuvert ? 'Fermer le menu' : 'Ouvrir le menu'}
            >
              {menuOuvert ? <IconeFermer /> : <IconeMenu />}
            </button>
            <div className="fil-ariane">
              <span>IIT Stages</span>
              <span aria-hidden="true">/</span>
              <strong>{pageCourante?.titre ?? 'Accueil'}</strong>
            </div>
          </div>
          <div className="topbar-droite">
            <span className="pilule-annee">Année universitaire 2026–2027</span>
          </div>
        </header>

        <main className="page">
          <Routes>
            {pages.map((p) => <Route key={p.chemin} path={p.chemin} element={p.page} />)}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
      </div>
    </div>
  )
}

function AccueilEnseignant() {
  return (
    <section className="carte">
      <span className="sur-titre">Espace Enseignant</span>
      <h1>Suivi de vos étudiants</h1>
      <p className="discret">
        L’encadrement, la validation des étapes et la planification des réunions s’effectuent dans l’interface web dédiée.
      </p>
      <div className="actions" style={{ marginTop: '1.25rem' }}>
        <a className="bouton or" href="/enseignant/etudiants">Accéder à mes étudiants</a>
      </div>
    </section>
  )
}
