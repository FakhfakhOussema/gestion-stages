// Fonctions communes aux pages de l'enseignant et de l'étudiant

// Appeler l'API REST et retourner la réponse JSON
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
            // réponse sans JSON : garder le code d'erreur
        }
        throw new Error(message);
    }
    return texte ? JSON.parse(texte) : null;
}

// Exécuter une action et afficher un message de réussite ou d'erreur
async function executer(action, messageSucces) {
    try {
        await action();
        if (messageSucces) afficherMessage(messageSucces, 'success');
    } catch (erreur) {
        afficherMessage(erreur.message, 'danger');
    }
}

// Remplacer les caractères HTML du texte saisi
function echapper(texte) {
    const div = document.createElement('div');
    div.textContent = texte == null ? '' : texte;
    return div.innerHTML.replace(/"/g, '&quot;');
}

// Afficher une date au format jour/mois/année, avec l'heure si elle existe
function formaterDate(date) {
    if (!date) return '';
    const parties = date.split('T');
    const jour = parties[0].split('-').reverse().join('/');
    return parties[1] ? jour + ' ' + parties[1].substring(0, 5) : jour;
}

// Afficher une liste, ou un message si elle est vide
function afficherListe(id, elements, modele, messageVide) {
    document.getElementById(id).innerHTML = elements.length
        ? elements.map(modele).join('')
        : '<p class="text-muted">' + messageVide + '</p>';
}

// Afficher un message et masquer les messages de réussite après un délai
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

// Afficher le contenu de l'onglet choisi
const boutonsOnglets = document.querySelectorAll('[data-onglet]');
boutonsOnglets.forEach(bouton => bouton.addEventListener('click', () => {
    boutonsOnglets.forEach(b => {
        b.setAttribute('aria-selected', b === bouton);
        document.getElementById(b.dataset.onglet).classList.toggle('cache', b !== bouton);
    });
}));

const STATUTS = { PREVU: 'Prévu', EN_COURS: 'En cours', TERMINE: 'Terminé' };
const TYPES = { OBSERVATION: 'Observation', RECOMMANDATION: 'Recommandation' };

// Afficher le résumé du stage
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
