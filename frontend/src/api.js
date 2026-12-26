// Seul fichier qui parle à l'API REST.

export class ErreurApi extends Error {
  constructor(statut, message, erreurs = {}) {
    super(message)
    this.statut = statut
    this.erreurs = erreurs // { champ: message } pour les formulaires
  }
}

let quandDeconnecte = () => {}
export const surDeconnexion = (fonction) => { quandDeconnecte = fonction }

function jetonCsrf() {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie ? decodeURIComponent(cookie.slice('XSRF-TOKEN='.length)) : ''
}

async function appeler(methode, url, corps) {
  const options = { method: methode, credentials: 'same-origin', headers: { Accept: 'application/json' } }
  if (methode !== 'GET') options.headers['X-XSRF-TOKEN'] = jetonCsrf()
  if (corps instanceof URLSearchParams) {
    options.body = corps
  } else if (corps) {
    options.headers['Content-Type'] = 'application/json'
    options.body = JSON.stringify(corps)
  }

  let reponse
  try {
    reponse = await fetch(url, options)
  } catch {
    throw new ErreurApi(0, 'Le serveur ne répond pas. Vérifiez que l’application est démarrée.')
  }
  if (reponse.status === 204) return null

  const donnees = await reponse.json().catch(() => null)
  if (!reponse.ok) {
    if (reponse.status === 401 && url !== '/api/login') quandDeconnecte()
    throw new ErreurApi(reponse.status, donnees?.detail ?? 'Une erreur est survenue. Réessayez.', donnees?.erreurs)
  }
  return donnees
}

export const api = {
  connexion: async (email, motDePasse) => {
    // La déconnexion efface le jeton CSRF : une lecture suffit pour en recevoir un nouveau.
    if (!jetonCsrf()) await api.moi().catch(() => {})
    return appeler('POST', '/api/login', new URLSearchParams({ username: email, password: motDePasse }))
  },
  deconnexion: () => appeler('POST', '/api/logout'),
  moi: () => appeler('GET', '/api/moi'),

  monStage: () => appeler('GET', '/api/mon-stage'),
  declarerAvancement: (etapeId, pourcentage, commentaire) =>
    appeler('PATCH', `/api/etapes/${etapeId}/avancement`, { pourcentage, commentaire }),
  livrables: () => appeler('GET', '/api/mon-stage/livrables'),
  deposerLivrable: (titre, url) => appeler('POST', '/api/mon-stage/livrables', { titre, url }),
  supprimerLivrable: (id) => appeler('DELETE', `/api/livrables/${id}`),
  observations: () => appeler('GET', '/api/mon-stage/observations'),
  reunions: () => appeler('GET', '/api/mon-stage/reunions'),

  stages: (statut) => appeler('GET', statut ? `/api/stages?statut=${statut}` : '/api/stages'),
  statistiques: () => appeler('GET', '/api/statistiques'),
}
