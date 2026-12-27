// Fonctions utilisées par les deux pages

// Évite que du texte saisi par un utilisateur soit interprété comme du HTML
function echapper(texte) {
    const div = document.createElement('div');
    div.textContent = texte == null ? '' : texte;
    return div.innerHTML.replace(/"/g, '&quot;');
}

// 2026-12-27 ou 2026-12-27T14:30:00 devient 27/12/2026 ou 27/12/2026 14:30
function formaterDate(date) {
    if (!date) return '';
    const parties = date.split('T');
    const jour = parties[0].split('-').reverse().join('/');
    return parties[1] ? jour + ' ' + parties[1].substring(0, 5) : jour;
}

// Remplit un élément de la page, ou affiche un message si la liste est vide
function afficherListe(id, elements, modele, messageVide) {
    document.getElementById(id).innerHTML = elements.length
        ? elements.map(modele).join('')
        : '<p class="text-muted">' + messageVide + '</p>';
}

function afficherMessage(texte, type) {
    const zone = document.getElementById('message');
    zone.className = 'alert alert-' + type;
    zone.textContent = texte;
}

function modeleObservation(o) {
    const couleur = o.type === 'RECOMMANDATION' ? 'warning' : 'info';
    return '<p><span class="label label-' + couleur + '">' + echapper(o.type) + '</span> '
        + formaterDate(o.date) + ' : ' + echapper(o.contenu) + '</p>';
}

function modeleAvancement(a) {
    const p = Number(a.pourcentage);
    return '<p>' + formaterDate(a.date) + ' : ' + echapper(a.description) + '</p>'
        + '<div class="progress"><div class="progress-bar" style="width:' + p + '%">' + p + ' %</div></div>';
}

function modeleLivrable(l) {
    return '<p><a href="' + echapper(l.lien) + '" target="_blank" rel="noopener">' + echapper(l.titre)
        + '</a> (déposé le ' + formaterDate(l.dateDepot) + ')</p>';
}
