// Fonctions utilisées par les deux pages

// Appelle l'API REST et renvoie la réponse JSON, ou une erreur avec le message du serveur
async function appelerApi(url, methode = 'GET', corps = null) {
    const options = { method: methode, headers: { 'Accept': 'application/json' } };
    if (corps) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(corps);
    }
    const reponse = await fetch(url, options);
    if (reponse.status === 401) {
        window.location.href = '/login';
        throw new Error('Votre session a expiré');
    }
    const texte = await reponse.text();
    if (!reponse.ok) {
        let message = reponse.status === 403 ? 'Votre rôle ne permet pas d\'ouvrir cette page' : 'Erreur ' + reponse.status;
        try {
            message = JSON.parse(texte).message || message;
        } catch (e) {
            // la réponse n'est pas du JSON : on garde le code d'erreur
        }
        throw new Error(message);
    }
    return texte ? JSON.parse(texte) : null;
}

// Exécute une action et affiche son résultat ou son erreur
async function executer(action, messageSucces) {
    try {
        await action();
        if (messageSucces) afficherMessage(messageSucces, 'success');
    } catch (erreur) {
        afficherMessage(erreur.message, 'danger');
    }
}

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

// Une réussite disparaît seule, une erreur reste affichée
let minuteur;
function afficherMessage(texte, type) {
    const zone = document.getElementById('message');
    zone.className = 'alert alert-' + type;
    zone.textContent = texte;
    clearTimeout(minuteur);
    if (type === 'success') {
        minuteur = setTimeout(() => { zone.textContent = ''; }, 5000);
    }
}

// Onglets : chaque bouton affiche le bloc dont l'id est dans data-onglet
const boutonsOnglets = document.querySelectorAll('[data-onglet]');
boutonsOnglets.forEach(bouton => bouton.addEventListener('click', () => {
    boutonsOnglets.forEach(b => {
        b.setAttribute('aria-selected', b === bouton);
        document.getElementById(b.dataset.onglet).classList.toggle('cache', b !== bouton);
    });
}));

const STATUTS = { PREVU: 'Prévu', EN_COURS: 'En cours', TERMINE: 'Terminé' };
const TYPES = { OBSERVATION: 'Observation', RECOMMANDATION: 'Recommandation' };

// Résumé du stage : une ligne par information importante
function afficherResume(suivi, personne, nom) {
    const s = suivi.stage;
    const validees = suivi.etapes.filter(e => e.validee).length;
    const avancement = suivi.avancements.length ? Number(suivi.avancements[0].pourcentage) + ' %' : 'non déclaré';
    const infos = [
        ['Statut', '<span class="etiquette statut-' + s.statut + '">' + STATUTS[s.statut] + '</span>'],
        [personne, echapper(nom)],
        ['Entreprise', echapper(s.entreprise)],
        ['Période', formaterDate(s.dateDebut) + ' au ' + formaterDate(s.dateFin)],
        ['Avancement', avancement],
        ['Étapes validées', validees + ' sur ' + suivi.etapes.length]
    ];
    document.getElementById('titre').textContent = s.sujet;
    document.getElementById('infos').innerHTML = infos
        .map(i => '<div><dt>' + i[0] + '</dt><dd>' + i[1] + '</dd></div>').join('');
}

function modeleObservation(o) {
    return '<div class="element"><div class="element-titre"><span class="etiquette type-' + o.type + '">' + TYPES[o.type]
        + '</span><span>' + formaterDate(o.date) + '</span></div><p>' + echapper(o.contenu) + '</p></div>';
}

function modeleAvancement(a) {
    const p = Number(a.pourcentage);
    return '<div class="element"><div class="element-titre"><strong>' + p + ' %</strong><span>' + formaterDate(a.date)
        + '</span></div><div class="jauge"><span style="width:' + p + '%"></span></div><p>'
        + echapper(a.description) + '</p></div>';
}

function modeleLivrable(l) {
    return '<div class="element"><div class="element-titre"><a href="' + echapper(l.lien) + '" target="_blank" rel="noopener">'
        + echapper(l.titre) + '</a><span>' + formaterDate(l.dateDepot) + '</span></div></div>';
}

// actions : boutons ajoutés par la page de l'enseignant
function modeleReunion(r, actions = '') {
    return '<div class="element"><div class="element-titre"><strong>' + echapper(r.sujet) + '</strong><span>'
        + formaterDate(r.dateHeure) + '</span></div>'
        + (r.compteRendu ? '<p>' + echapper(r.compteRendu) + '</p>' : '') + actions + '</div>';
}

function modeleEtape(e, bouton = '') {
    return '<div class="etape' + (e.validee ? ' etape-validee' : '') + '"><strong>' + e.ordre + '. ' + echapper(e.intitule)
        + '</strong><small>' + (e.validee ? 'Validée le ' + formaterDate(e.dateValidation) : 'En attente') + '</small>'
        + (e.validee ? '' : bouton) + '</div>';
}
