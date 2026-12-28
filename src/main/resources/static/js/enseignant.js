let suiviCourant = null;

async function chargerStages() {
    const stages = await appelerApi('/api/enseignant/stages');
    afficherListe('stages', stages, s =>
        '<a href="#" class="list-group-item" onclick="ouvrirStage(' + s.id + '); return false;">'
        + echapper(s.etudiant) + ' (' + echapper(s.classe) + ')<br><small>' + echapper(s.sujet) + '</small></a>',
        'Aucun étudiant affecté.');
}

function ouvrirStage(id) {
    executer(async () => {
        await chargerSuivi(id);
        viderFormulaireReunion();
        document.getElementById('formObservation').reset();
    });
}

async function chargerSuivi(id) {
    suiviCourant = await appelerApi('/api/enseignant/stages/' + id);
    afficherDetail();
}

function viderFormulaireReunion() {
    document.getElementById('formReunion').reset();
    document.getElementById('reunionId').value = '';
}

function afficherDetail() {
    const s = suiviCourant.stage;
    document.getElementById('detail').classList.remove('cache');
    document.getElementById('titre').textContent = s.sujet;
    document.getElementById('infos').textContent = s.etudiant + ', ' + s.entreprise + ', du '
        + formaterDate(s.dateDebut) + ' au ' + formaterDate(s.dateFin) + ' (' + s.statut + ')';

    afficherListe('etapes', suiviCourant.etapes, e => e.validee
        ? '<p class="etape-validee">' + e.ordre + '. ' + echapper(e.intitule)
            + ' : validée le ' + formaterDate(e.dateValidation) + '</p>'
        : '<p>' + e.ordre + '. ' + echapper(e.intitule)
            + ' <button class="btn btn-success btn-xs" onclick="validerEtape(' + e.id + ')">Valider</button></p>',
        'Aucune étape.');

    afficherListe('reunions', suiviCourant.reunions, r =>
        '<p>' + formaterDate(r.dateHeure) + ' : ' + echapper(r.sujet)
        + ' <button class="btn btn-default btn-xs" onclick="modifierReunion(' + r.id + ')">Modifier</button>'
        + ' <button class="btn btn-danger btn-xs" onclick="supprimerReunion(' + r.id + ')">Supprimer</button>'
        + '<br><small>' + echapper(r.compteRendu) + '</small></p>',
        'Aucune réunion.');

    afficherListe('observations', suiviCourant.observations, modeleObservation, 'Aucune observation.');
    afficherListe('avancements', suiviCourant.avancements, modeleAvancement, 'Aucun avancement déclaré.');
    afficherListe('livrables', suiviCourant.livrables, modeleLivrable, 'Aucun livrable déposé.');
}

// Remplit le formulaire avec la réunion choisie
function modifierReunion(id) {
    const r = suiviCourant.reunions.find(x => x.id === id);
    document.getElementById('reunionId').value = r.id;
    document.getElementById('reunionDate').value = r.dateHeure.substring(0, 16);
    document.getElementById('reunionSujet').value = r.sujet;
    document.getElementById('reunionCompteRendu').value = r.compteRendu || '';
}

function validerEtape(id) {
    executer(async () => {
        await appelerApi('/api/enseignant/etapes/' + id + '/valider', 'PUT');
        await chargerSuivi(suiviCourant.stage.id);
    }, 'Étape validée.');
}

function supprimerReunion(id) {
    executer(async () => {
        await appelerApi('/api/enseignant/reunions/' + id, 'DELETE');
        viderFormulaireReunion();
        await chargerSuivi(suiviCourant.stage.id);
    }, 'Réunion supprimée.');
}

document.getElementById('formReunion').addEventListener('submit', e => {
    e.preventDefault();
    const id = document.getElementById('reunionId').value;
    const reunion = {
        dateHeure: document.getElementById('reunionDate').value,
        sujet: document.getElementById('reunionSujet').value,
        compteRendu: document.getElementById('reunionCompteRendu').value
    };
    executer(async () => {
        if (id) {
            await appelerApi('/api/enseignant/reunions/' + id, 'PUT', reunion);
        } else {
            await appelerApi('/api/enseignant/stages/' + suiviCourant.stage.id + '/reunions', 'POST', reunion);
        }
        viderFormulaireReunion();
        await chargerSuivi(suiviCourant.stage.id);
    }, 'Réunion enregistrée.');
});

document.getElementById('formObservation').addEventListener('submit', e => {
    e.preventDefault();
    const observation = {
        type: document.getElementById('observationType').value,
        contenu: document.getElementById('observationContenu').value
    };
    executer(async () => {
        await appelerApi('/api/enseignant/stages/' + suiviCourant.stage.id + '/observations', 'POST', observation);
        document.getElementById('formObservation').reset();
        await chargerSuivi(suiviCourant.stage.id);
    }, 'Observation ajoutée.');
});

executer(chargerStages);
