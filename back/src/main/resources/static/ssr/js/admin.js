// Mettre en évidence la page ouverte dans le menu
document.querySelectorAll('.menu a').forEach(lien => {
    const page = window.location.pathname;
    const adresse = lien.getAttribute('href');
    if (page === adresse || (adresse !== '/admin' && page.startsWith(adresse))) {
        lien.classList.add('actif');
        lien.setAttribute('aria-current', 'page');
    }
});

// Filtrer les lignes d'un tableau pendant la saisie
const filtre = document.getElementById('filtre');
if (filtre) {
    filtre.addEventListener('input', () => {
        const mot = filtre.value.trim().toLowerCase();
        document.querySelectorAll('tbody tr[data-texte]').forEach(ligne => {
            ligne.hidden = !ligne.dataset.texte.toLowerCase().includes(mot);
        });
    });
}
