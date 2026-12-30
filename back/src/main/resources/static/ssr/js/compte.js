// Affiche le nom et le rôle de l'utilisateur connecté dans la barre du haut
const ROLES = { ADMIN: 'Administrateur', ENSEIGNANT: 'Enseignant', ETUDIANT: 'Étudiant' };
const menuCompte = document.getElementById('compte');

fetch('/api/compte')
    .then(reponse => reponse.ok ? reponse.json() : Promise.reject())
    .then(compte => {
        document.getElementById('compteNom').textContent = compte.nom;
        document.getElementById('compteRole').textContent = ROLES[compte.role];
        document.getElementById('compteLogin').textContent = 'Login : ' + compte.login;
    })
    .catch(() => { /* la barre garde « Mon compte » et la déconnexion reste possible */ });

// Ferme la liste avec un clic ailleurs ou la touche Échap
document.addEventListener('click', e => {
    if (!menuCompte.contains(e.target)) menuCompte.open = false;
});
document.addEventListener('keydown', e => {
    if (e.key === 'Escape') menuCompte.open = false;
});
