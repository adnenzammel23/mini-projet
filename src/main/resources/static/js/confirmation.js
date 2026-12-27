// Demande une confirmation avant d'envoyer un formulaire marqué data-confirmer.
document.addEventListener('submit', (evenement) => {
  const question = evenement.target.dataset.confirmer
  if (question && !window.confirm(question)) evenement.preventDefault()
})
