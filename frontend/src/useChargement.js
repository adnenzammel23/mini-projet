import { useCallback, useEffect, useState } from 'react'

/** Charge des données et expose les états d'attente et d'erreur. `charger` doit être stable. */
export function useChargement(charger) {
  const [etat, setEtat] = useState({ donnees: null, erreur: null, enCours: true })
  const [essai, setEssai] = useState(0)

  useEffect(() => {
    let actif = true
    setEtat((e) => ({ ...e, erreur: null, enCours: true }))
    charger().then(
      (donnees) => actif && setEtat({ donnees, erreur: null, enCours: false }),
      (erreur) => actif && setEtat({ donnees: null, erreur, enCours: false }),
    )
    return () => { actif = false }
  }, [charger, essai])

  const recharger = useCallback(() => setEssai((n) => n + 1), [])
  return { ...etat, recharger }
}
