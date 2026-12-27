function afficherStage(s) {
    document.getElementById('titre').textContent = s.sujet;
    document.getElementById('infos').textContent = s.entreprise + ', encadrant : ' + (s.encadrant || 'non affecté') + ', du '
        + formaterDate(s.dateDebut) + ' au ' + formaterDate(s.dateFin) + ' (' + s.statut + ')';

    afficherListe('etapes', s.etapes, e =>
        '<p' + (e.validee ? ' class="etape-validee"' : '') + '>' + e.ordre + '. ' + echapper(e.intitule)
        + (e.validee ? ' : validée le ' + formaterDate(e.dateValidation) : ' : en attente') + '</p>',
        'Aucune étape.');
    afficherListe('reunions', s.reunions, r =>
        '<p>' + formaterDate(r.dateHeure) + ' : ' + echapper(r.sujet)
        + '<br><small>' + echapper(r.compteRendu) + '</small></p>',
        'Aucune réunion.');
    afficherListe('observations', s.observations, modeleObservation, 'Aucune observation.');
    afficherListe('avancements', s.avancements, modeleAvancement, 'Aucun avancement déclaré.');
    afficherListe('livrables', s.livrables, modeleLivrable, 'Aucun livrable déposé.');
}

// Ces actions seront reliées à l'API REST dans la branche feature/api-etudiant
document.getElementById('formAvancement').addEventListener('submit', e => {
    e.preventDefault();
    afficherMessage('Maquette : la déclaration sera reliée à l\'API.', 'info');
});

document.getElementById('formLivrable').addEventListener('submit', e => {
    e.preventDefault();
    afficherMessage('Maquette : le dépôt sera relié à l\'API.', 'info');
});

afficherStage(STAGES_EXEMPLE[0]);
