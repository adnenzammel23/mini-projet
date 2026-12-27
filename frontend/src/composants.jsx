export function Badge({ statut, libelles }) {
  return (
    <span className={`badge badge-${statut}`}>
      <span className="badge-point" aria-hidden="true" />
      {libelles[statut] ?? statut}
    </span>
  )
}

export function Vide({ titre, children }) {
  return (
    <div className="vide">
      <strong>{titre}</strong>
      {children && <p>{children}</p>}
    </div>
  )
}

/** Affiche le squelette d'attente, l'erreur ou le contenu selon l'état de useChargement. */
export function Chargement({ etat, children }) {
  if (etat.erreur?.statut === 404) return <Vide titre={etat.erreur.message} />
  if (etat.erreur) {
    return (
      <div className="alerte" role="alert">
        <span>{etat.erreur.message}</span>
        <button type="button" className="secondaire" onClick={etat.recharger}>Réessayer</button>
      </div>
    )
  }
  if (etat.donnees === null) {
    return (
      <div className="attente-grille" role="status" aria-label="Chargement en cours">
        <div className="squelette" style={{ height: '130px' }} />
        <div className="squelette" style={{ height: '90px' }} />
        <div className="squelette" style={{ height: '90px' }} />
      </div>
    )
  }
  return children(etat.donnees)
}

export function Champ({ label, erreur, id, children }) {
  return (
    <div className="champ">
      <label htmlFor={id}>{label}</label>
      {children}
      {erreur && <p className="erreur-champ" id={`${id}-erreur`}>{erreur}</p>}
    </div>
  )
}

export function Progression({ valeur, label }) {
  const pct = Math.max(0, Math.min(100, valeur ?? 0))
  return (
    <div
      className="progression"
      role="progressbar"
      aria-label={label}
      aria-valuenow={pct}
      aria-valuemin={0}
      aria-valuemax={100}
    >
      <span style={{ width: `${pct}%` }} />
    </div>
  )
}

export function AnneauProgression({ valeur, taille = 76, epaisseur = 7 }) {
  const pct = Math.max(0, Math.min(100, valeur ?? 0))
  const rayon = (taille - epaisseur) / 2
  const circonference = 2 * Math.PI * rayon
  const decalage = circonference - (pct / 100) * circonference

  return (
    <svg width={taille} height={taille} className="anneau-svg" aria-hidden="true">
      <circle
        className="anneau-fond"
        cx={taille / 2}
        cy={taille / 2}
        r={rayon}
        strokeWidth={epaisseur}
      />
      <circle
        className="anneau-valeur"
        cx={taille / 2}
        cy={taille / 2}
        r={rayon}
        strokeWidth={epaisseur}
        strokeDasharray={circonference}
        strokeDashoffset={decalage}
      />
    </svg>
  )
}

/** Barres horizontales classées : rang, barre dégradée et volume. */
export function Barres({ titre, icone, valeurs }) {
  const lignes = Object.entries(valeurs).sort(([a, x], [b, y]) => y - x || a.localeCompare(b))
  const max = Math.max(1, ...lignes.map(([, n]) => n))
  return (
    <section className="carte">
      <div className="carte-entete">
        <div className="carte-titre-icone">
          {icone && <span className="icone-pastille">{icone}</span>}
          <h2>{titre}</h2>
        </div>
        <span className="discret chiffre">{lignes.length} entrée{lignes.length > 1 ? 's' : ''}</span>
      </div>
      {lignes.length === 0 ? (
        <p className="discret">Aucune donnée disponible.</p>
      ) : (
        <div className="barres-liste">
          {lignes.map(([nom, n], index) => (
            <div key={nom}>
              <div className="barre-ligne-entete">
                <span className="barre-nom">
                  <span className="barre-rang">#{index + 1}</span>
                  <span>{nom}</span>
                </span>
                <span className="barre-compte">{n} stage{n > 1 ? 's' : ''}</span>
              </div>
              <div className="barre-piste">
                <div className="barre-remplissage" style={{ width: `${(n / max) * 100}%` }} />
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  )
}

export function initiales(nomComplet = '') {
  return nomComplet
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() ?? '')
    .join('') || 'IIT'
}
