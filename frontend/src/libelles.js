export const STATUTS_STAGE = { PLANIFIE: 'Planifié', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé' }
export const STATUTS_ETAPE = { A_FAIRE: 'À faire', EN_COURS: 'En cours', SOUMISE: 'Soumise', VALIDEE: 'Validée' }
export const STATUTS_REUNION = { PLANIFIEE: 'Planifiée', TENUE: 'Tenue', ANNULEE: 'Annulée' }
export const TYPES_OBSERVATION = { OBSERVATION: 'Observation', RECOMMANDATION: 'Recommandation' }

const jour = new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'long', year: 'numeric' })
const jourHeure = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'full', timeStyle: 'short' })

// L'API renvoie « 2027-02-01 » ou « 2027-02-01T10:00:00 », en heure locale.
const versDate = (texte) => new Date(texte.includes('T') ? texte : `${texte}T00:00:00`)
export const formaterDate = (texte) => jour.format(versDate(texte))
export const formaterDateHeure = (texte) => jourHeure.format(versDate(texte))
