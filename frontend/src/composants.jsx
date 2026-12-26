export function Badge({ statut, libelles }) {
  return <span className={`badge badge-${statut}`}>{libelles[statut] ?? statut}</span>
}

export function Vide({ titre, children }) {
  return <div className="vide"><strong>{titre}</strong>{children && <p>{children}</p>}</div>
}

/** Affiche l'attente, l'erreur ou le contenu selon l'état de useChargement. */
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
  if (etat.donnees === null) return <p className="attente" role="status">Chargement…</p>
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
  return (
    <div className="progression" role="progressbar" aria-label={label}
      aria-valuenow={valeur} aria-valuemin={0} aria-valuemax={100}>
      <span style={{ width: `${valeur}%` }} />
    </div>
  )
}

/** Barres horizontales : une seule série, valeur écrite au bout de chaque barre. */
export function Barres({ titre, valeurs }) {
  const lignes = Object.entries(valeurs).sort(([a, x], [b, y]) => y - x || a.localeCompare(b))
  const max = Math.max(1, ...lignes.map(([, n]) => n))
  return (
    <section className="carte">
      <h2>{titre}</h2>
      {lignes.length === 0 ? <p className="discret">Aucune donnée.</p> : (
        <dl className="barres">
          {lignes.map(([nom, n]) => (
            <div key={nom}>
              <dt>{nom}</dt>
              <dd><span className="barre" style={{ width: `${(n / max) * 85}%` }} />{n}</dd>
            </div>
          ))}
        </dl>
      )}
    </section>
  )
}
