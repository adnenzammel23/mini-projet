import { useEffect, useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { initiales } from '../composants.jsx'
import {
  IconeCheck,
  IconeFermer,
  IconeObservations,
  IconeReunions,
  IconeVideo,
} from '../icons.jsx'

const PARTICIPANTS_DEMO = [
  {
    id: 'encadrant',
    nom: 'Dr. Sami Ben Ali',
    role: 'Encadrant académique · IIT',
    micro: true,
    camera: false,
    parle: true,
  },
  {
    id: 'tuteur',
    nom: 'Karim Trabelsi',
    role: 'Tuteur entreprise',
    micro: false,
    camera: false,
    parle: false,
  },
]

const ORDRE_DU_JOUR_INITIAL = [
  { id: 1, texte: 'Point sur l’avancement des étapes du stage', fait: true },
  { id: 2, texte: 'Revue des derniers livrables déposés', fait: false },
  { id: 3, texte: 'Blocages techniques et recommandations', fait: false },
  { id: 4, texte: 'Planification du prochain jalon', fait: false },
]

function formaterChrono(secondes) {
  const m = String(Math.floor(secondes / 60)).padStart(2, '0')
  const s = String(secondes % 60).padStart(2, '0')
  return `${m}:${s}`
}

export default function EspaceReunion({ utilisateur }) {
  const navigate = useNavigate()
  const location = useLocation()
  const reunion = location.state?.reunion

  const nomUtilisateur = utilisateur
    ? `${utilisateur.prenom} ${utilisateur.nom}`
    : 'Étudiant (Mode Démo)'
  const titreReunion = reunion?.titre ?? 'Réunion de suivi de stage — IIT Sfax'

  const [microActif, setMicroActif] = useState(true)
  const [cameraActive, setCameraActive] = useState(false)
  const [partageActif, setPartageActif] = useState(false)
  const [mainLevee, setMainLevee] = useState(false)
  const [onglet, setOnglet] = useState('chat') // 'chat' | 'notes' | 'participants'
  const [panneauOuvert, setPanneauOuvert] = useState(true)
  const [secondes, setSecondes] = useState(0)
  const [erreurMedia, setErreurMedia] = useState(null)

  const [messages, setMessages] = useState([
    {
      id: 1,
      auteur: 'Dr. Sami Ben Ali',
      heure: 'À l’instant',
      texte: 'Bonjour ! Bienvenue dans la salle de suivi. Nous pouvons commencer dès que vous êtes prêt.',
      moi: false,
    },
  ])
  const [nouveauMessage, setNouveauMessage] = useState('')
  const [ordreDuJour, setOrdreDuJour] = useState(ORDRE_DU_JOUR_INITIAL)
  const [notes, setNotes] = useState(
    reunion?.compteRendu ??
      'Points clés :\n- Architecture validée\n- Prochain livrable prévu pour la semaine prochaine.',
  )
  const [copieOk, setCopieOk] = useState(false)

  const videoRef = useRef(null)
  const ecranRef = useRef(null)
  const fluxCameraRef = useRef(null)
  const fluxEcranRef = useRef(null)

  // Chronomètre de la réunion
  useEffect(() => {
    const id = setInterval(() => setSecondes((s) => s + 1), 1000)
    return () => clearInterval(id)
  }, [])

  // Nettoyage des flux média à la sortie
  useEffect(() => {
    return () => {
      fluxCameraRef.current?.getTracks().forEach((t) => t.stop())
      fluxEcranRef.current?.getTracks().forEach((t) => t.stop())
    }
  }, [])

  async function basculerCamera() {
    setErreurMedia(null)
    if (cameraActive) {
      fluxCameraRef.current?.getTracks().forEach((t) => t.stop())
      fluxCameraRef.current = null
      if (videoRef.current) videoRef.current.srcObject = null
      setCameraActive(false)
      return
    }
    if (!navigator.mediaDevices?.getUserMedia) {
      setErreurMedia('Caméra non disponible dans ce navigateur (mode avatar actif).')
      return
    }
    try {
      const flux = await navigator.mediaDevices.getUserMedia({ video: true, audio: false })
      fluxCameraRef.current = flux
      setCameraActive(true)
      requestAnimationFrame(() => {
        if (videoRef.current) videoRef.current.srcObject = flux
      })
    } catch {
      setErreurMedia('Accès caméra refusé ou aucun périphérique détecté (mode avatar actif).')
    }
  }

  async function basculerPartage() {
    setErreurMedia(null)
    if (partageActif) {
      fluxEcranRef.current?.getTracks().forEach((t) => t.stop())
      fluxEcranRef.current = null
      if (ecranRef.current) ecranRef.current.srcObject = null
      setPartageActif(false)
      return
    }
    if (!navigator.mediaDevices?.getDisplayMedia) {
      setPartageActif(true) // Fallback vers aperçu présentation simulé
      return
    }
    try {
      const flux = await navigator.mediaDevices.getDisplayMedia({ video: true })
      fluxEcranRef.current = flux
      flux.getVideoTracks()[0].onended = () => {
        setPartageActif(false)
        fluxEcranRef.current = null
      }
      setPartageActif(true)
      requestAnimationFrame(() => {
        if (ecranRef.current) ecranRef.current.srcObject = flux
      })
    } catch {
      // L'utilisateur a annulé la fenêtre de partage
    }
  }

  function envoyerMessage(e) {
    e.preventDefault()
    const texte = nouveauMessage.trim()
    if (!texte) return
    const msg = {
      id: Date.now(),
      auteur: nomUtilisateur,
      heure: formaterChrono(secondes),
      texte,
      moi: true,
    }
    setMessages((prev) => [...prev, msg])
    setNouveauMessage('')
  }

  function basculerPoint(id) {
    setOrdreDuJour((prev) => prev.map((p) => (p.id === id ? { ...p, fait: !p.fait } : p)))
  }

  function copierNotes() {
    navigator.clipboard?.writeText(notes).then(() => {
      setCopieOk(true)
      setTimeout(() => setCopieOk(false), 2000)
    })
  }

  function quitter() {
    fluxCameraRef.current?.getTracks().forEach((t) => t.stop())
    fluxEcranRef.current?.getTracks().forEach((t) => t.stop())
    navigate(utilisateur ? '/reunions' : '/')
  }

  return (
    <div className="salle-reunion">
      <header className="salle-entete">
        <div className="salle-entete-gauche">
          <span className="badge-direct">
            <span className="point-direct" aria-hidden="true" />
            En direct
          </span>
          <div>
            <h1>{titreReunion}</h1>
            <p className="discret" style={{ color: '#94a3b8', margin: 0 }}>
              Espace visioconférence · Mode démonstration frontend
            </p>
          </div>
        </div>
        <div className="salle-entete-droite">
          <span className="chrono-pilule chiffre" aria-label="Durée de la réunion">
            {formaterChrono(secondes)}
          </span>
          <button
            type="button"
            className="secondaire"
            style={{ background: 'rgba(255,255,255,0.08)', color: '#fff', borderColor: 'rgba(255,255,255,0.18)' }}
            onClick={() => setPanneauOuvert((o) => !o)}
          >
            <IconeObservations width={16} height={16} />
            {panneauOuvert ? 'Masquer le panneau' : 'Chat & Notes'}
          </button>
        </div>
      </header>

      {erreurMedia && (
        <div className="salle-info-banner" role="status">
          <span>{erreurMedia}</span>
          <button type="button" className="btn-oeil" style={{ position: 'static', color: '#fde047' }} onClick={() => setErreurMedia(null)}>
            <IconeFermer width={15} height={15} />
          </button>
        </div>
      )}

      <div className="salle-corps">
        <section className="salle-scene" aria-label="Flux vidéo des participants">
          {partageActif && (
            <div className="tuile-partage">
              <div className="tuile-partage-entete">
                <span>Partage d’écran actif — {nomUtilisateur}</span>
                <button type="button" className="danger" style={{ padding: '0.25rem 0.65rem', fontSize: '0.78rem' }} onClick={basculerPartage}>
                  Arrêter le partage
                </button>
              </div>
              {fluxEcranRef.current ? (
                <video ref={ecranRef} autoPlay playsInline muted className="video-flux" />
              ) : (
                <div className="partage-apercu-demo">
                  <IconeReunions width={32} height={32} />
                  <strong>Présentation de stage — Avancement & Architecture</strong>
                  <p>Aperçu simulé du partage d’écran (sans flux système).</p>
                </div>
              )}
            </div>
          )}

          <div className={`grille-videos ${partageActif ? 'compacte' : ''}`}>
            {/* Tuile de l'utilisateur courant */}
            <div className={`tuile-video ${microActif ? 'parle' : ''}`}>
              {cameraActive ? (
                <video ref={videoRef} autoPlay playsInline muted className="video-flux miroir" />
              ) : (
                <div className="video-avatar-fond">
                  <span className="video-avatar-cercle">{initiales(nomUtilisateur)}</span>
                </div>
              )}
              <div className="tuile-video-pied">
                <span className="tuile-nom">
                  {nomUtilisateur} <em>(Vous)</em>
                </span>
                <div className="tuile-etats">
                  {mainLevee && <span className="etat-pilule or">Main levée</span>}
                  <span className={`etat-pilule ${microActif ? 'vert' : 'rouge'}`}>
                    {microActif ? 'Micro activé' : 'Muet'}
                  </span>
                </div>
              </div>
            </div>

            {/* Tuiles des participants simulés */}
            {PARTICIPANTS_DEMO.map((p) => (
              <div className={`tuile-video ${p.parle ? 'parle' : ''}`} key={p.id}>
                <div className="video-avatar-fond">
                  <span className="video-avatar-cercle secondaire">{initiales(p.nom)}</span>
                </div>
                <div className="tuile-video-pied">
                  <div>
                    <span className="tuile-nom">{p.nom}</span>
                    <span className="tuile-role">{p.role}</span>
                  </div>
                  <span className={`etat-pilule ${p.micro ? 'vert' : 'rouge'}`}>
                    {p.micro ? 'Micro activé' : 'Muet'}
                  </span>
                </div>
              </div>
            ))}
          </div>

          <div className="dock-controles" role="toolbar" aria-label="Contrôles de la réunion">
            <button
              type="button"
              className={`btn-controle ${microActif ? '' : 'inactif'}`}
              onClick={() => setMicroActif((m) => !m)}
            >
              {microActif ? 'Couper micro' : 'Activer micro'}
            </button>
            <button
              type="button"
              className={`btn-controle ${cameraActive ? 'actif-bleu' : ''}`}
              onClick={basculerCamera}
            >
              <IconeVideo width={16} height={16} />
              {cameraActive ? 'Arrêter caméra' : 'Activer caméra'}
            </button>
            <button
              type="button"
              className={`btn-controle ${partageActif ? 'actif-or' : ''}`}
              onClick={basculerPartage}
            >
              {partageActif ? 'Arrêter partage' : 'Partager écran'}
            </button>
            <button
              type="button"
              className={`btn-controle ${mainLevee ? 'actif-or' : ''}`}
              onClick={() => setMainLevee((h) => !h)}
            >
              {mainLevee ? 'Baisser la main' : 'Lever la main'}
            </button>
            <button type="button" className="danger" onClick={quitter}>
              Quitter
            </button>
          </div>
        </section>

        {panneauOuvert && (
          <aside className="salle-panneau" aria-label="Outils de réunion">
            <div className="panneau-onglets" role="tablist">
              <button
                type="button"
                role="tab"
                aria-selected={onglet === 'chat'}
                className={onglet === 'chat' ? 'actif' : ''}
                onClick={() => setOnglet('chat')}
              >
                Chat ({messages.length})
              </button>
              <button
                type="button"
                role="tab"
                aria-selected={onglet === 'notes'}
                className={onglet === 'notes' ? 'actif' : ''}
                onClick={() => setOnglet('notes')}
              >
                Ordre du jour
              </button>
              <button
                type="button"
                role="tab"
                aria-selected={onglet === 'participants'}
                className={onglet === 'participants' ? 'actif' : ''}
                onClick={() => setOnglet('participants')}
              >
                Participants ({PARTICIPANTS_DEMO.length + 1})
              </button>
            </div>

            {onglet === 'chat' && (
              <div className="panneau-contenu chat-boite">
                <ul className="chat-messages">
                  {messages.map((m) => (
                    <li key={m.id} className={`chat-msg ${m.moi ? 'moi' : ''}`}>
                      <div className="chat-msg-meta">
                        <strong>{m.auteur}</strong>
                        <span className="chiffre">{m.heure}</span>
                      </div>
                      <p>{m.texte}</p>
                    </li>
                  ))}
                </ul>
                <form className="chat-form" onSubmit={envoyerMessage}>
                  <input
                    type="text"
                    placeholder="Écrire un message…"
                    value={nouveauMessage}
                    onChange={(e) => setNouveauMessage(e.target.value)}
                  />
                  <button type="submit" className="or">Envoyer</button>
                </form>
              </div>
            )}

            {onglet === 'notes' && (
              <div className="panneau-contenu notes-boite">
                <h3>Points à aborder</h3>
                <ul className="agenda-liste">
                  {ordreDuJour.map((p) => (
                    <li key={p.id}>
                      <label className={`agenda-item ${p.fait ? 'fait' : ''}`}>
                        <input
                          type="checkbox"
                          checked={p.fait}
                          onChange={() => basculerPoint(p.id)}
                        />
                        <span>{p.texte}</span>
                      </label>
                    </li>
                  ))}
                </ul>

                <div style={{ marginTop: '1.1rem' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.4rem' }}>
                    <h3 style={{ margin: 0 }}>Compte rendu (brouillon)</h3>
                    <button type="button" className="secondaire" style={{ padding: '0.25rem 0.65rem', fontSize: '0.78rem' }} onClick={copierNotes}>
                      {copieOk ? <><IconeCheck width={14} height={14} /> Copié</> : 'Copier'}
                    </button>
                  </div>
                  <textarea
                    rows="6"
                    value={notes}
                    onChange={(e) => setNotes(e.target.value)}
                    style={{ width: '100%' }}
                  />
                </div>
              </div>
            )}

            {onglet === 'participants' && (
              <div className="panneau-contenu">
                <ul className="participants-liste">
                  <li className="participant-ligne">
                    <span className="avatar-sm">{initiales(nomUtilisateur)}</span>
                    <div style={{ flex: 1 }}>
                      <strong>{nomUtilisateur} (Vous)</strong>
                      <span className="discret" style={{ display: 'block', fontSize: '0.78rem' }}>
                        {microActif ? 'Micro activé' : 'Muet'} · {cameraActive ? 'Caméra active' : 'Caméra coupée'}
                      </span>
                    </div>
                  </li>
                  {PARTICIPANTS_DEMO.map((p) => (
                    <li className="participant-ligne" key={p.id}>
                      <span className="avatar-sm">{initiales(p.nom)}</span>
                      <div style={{ flex: 1 }}>
                        <strong>{p.nom}</strong>
                        <span className="discret" style={{ display: 'block', fontSize: '0.78rem' }}>
                          {p.role}
                        </span>
                      </div>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </aside>
        )}
      </div>
    </div>
  )
}
