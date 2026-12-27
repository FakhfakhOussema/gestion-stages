let stageCourant = null;

function afficherStages() {
    afficherListe('stages', STAGES_EXEMPLE, s =>
        '<a href="#" class="list-group-item" onclick="ouvrirStage(' + s.id + '); return false;">'
        + echapper(s.etudiant) + ' (' + echapper(s.classe) + ')<br><small>' + echapper(s.sujet) + '</small></a>',
        'Aucun étudiant affecté.');
}

function ouvrirStage(id) {
    stageCourant = STAGES_EXEMPLE.find(s => s.id === id);
    document.getElementById('formReunion').reset();
    document.getElementById('reunionId').value = '';
    document.getElementById('formObservation').reset();
    afficherDetail();
}

function afficherDetail() {
    const s = stageCourant;
    document.getElementById('detail').classList.remove('cache');
    document.getElementById('titre').textContent = s.sujet;
    document.getElementById('infos').textContent = s.etudiant + ', ' + s.entreprise + ', du '
        + formaterDate(s.dateDebut) + ' au ' + formaterDate(s.dateFin) + ' (' + s.statut + ')';

    afficherListe('etapes', s.etapes, e => e.validee
        ? '<p class="etape-validee">' + e.ordre + '. ' + echapper(e.intitule)
            + ' : validée le ' + formaterDate(e.dateValidation) + '</p>'
        : '<p>' + e.ordre + '. ' + echapper(e.intitule)
            + ' <button class="btn btn-success btn-xs" onclick="validerEtape(' + e.id + ')">Valider</button></p>',
        'Aucune étape.');

    afficherListe('reunions', s.reunions, r =>
        '<p>' + formaterDate(r.dateHeure) + ' : ' + echapper(r.sujet)
        + ' <button class="btn btn-default btn-xs" onclick="modifierReunion(' + r.id + ')">Modifier</button>'
        + ' <button class="btn btn-danger btn-xs" onclick="supprimerReunion(' + r.id + ')">Supprimer</button>'
        + '<br><small>' + echapper(r.compteRendu) + '</small></p>',
        'Aucune réunion.');

    afficherListe('observations', s.observations, modeleObservation, 'Aucune observation.');
    afficherListe('avancements', s.avancements, modeleAvancement, 'Aucun avancement déclaré.');
    afficherListe('livrables', s.livrables, modeleLivrable, 'Aucun livrable déposé.');
}

// Remplit le formulaire avec la réunion choisie
function modifierReunion(id) {
    const r = stageCourant.reunions.find(x => x.id === id);
    document.getElementById('reunionId').value = r.id;
    document.getElementById('reunionDate').value = r.dateHeure.substring(0, 16);
    document.getElementById('reunionSujet').value = r.sujet;
    document.getElementById('reunionCompteRendu').value = r.compteRendu || '';
}

// Ces actions seront reliées à l'API REST dans la branche feature/api-enseignant
function validerEtape(id) {
    afficherMessage('Maquette : la validation sera reliée à l\'API.', 'info');
}

function supprimerReunion(id) {
    afficherMessage('Maquette : la suppression sera reliée à l\'API.', 'info');
}

document.getElementById('formReunion').addEventListener('submit', e => {
    e.preventDefault();
    afficherMessage('Maquette : l\'enregistrement sera relié à l\'API.', 'info');
});

document.getElementById('formObservation').addEventListener('submit', e => {
    e.preventDefault();
    afficherMessage('Maquette : l\'ajout sera relié à l\'API.', 'info');
});

afficherStages();
