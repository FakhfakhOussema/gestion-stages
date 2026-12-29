let suiviCourant = null;

async function chargerStages() {
    const stages = await appelerApi('/api/enseignant/stages');
    afficherListe('stages', stages, s =>
        '<button type="button" class="etudiant" data-stage="' + s.id + '" onclick="ouvrirStage(' + s.id + ')"><strong>'
        + echapper(s.etudiant) + '</strong><small>' + echapper(s.classe) + ', ' + echapper(s.sujet) + '</small></button>',
        'Aucun étudiant affecté.');
    // le premier étudiant est ouvert directement
    if (stages.length) ouvrirStage(stages[0].id);
}

function ouvrirStage(id) {
    executer(async () => {
        await chargerSuivi(id);
        document.querySelectorAll('.etudiant').forEach(b =>
            b.classList.toggle('actif', b.dataset.stage === String(id)));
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
    document.getElementById('titreFormReunion').textContent = 'Planifier une réunion';
    document.getElementById('annulerReunion').classList.add('cache');
}

function afficherDetail() {
    document.getElementById('detail').classList.remove('cache');
    afficherResume(suiviCourant, 'Étudiant', suiviCourant.stage.etudiant);

    afficherListe('etapes', suiviCourant.etapes, e => modeleEtape(e,
        '<button class="btn btn-success btn-sm" onclick="validerEtape(' + e.id + ')">Valider</button>'),
        'Aucune étape.');
    afficherListe('reunions', suiviCourant.reunions, r => modeleReunion(r,
        '<div class="actions"><button class="btn btn-default btn-sm" onclick="modifierReunion(' + r.id + ')">Modifier</button>'
        + '<button class="btn btn-danger btn-sm" onclick="supprimerReunion(' + r.id + ')">Supprimer</button></div>'),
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
    document.getElementById('titreFormReunion').textContent = 'Modifier la réunion';
    document.getElementById('annulerReunion').classList.remove('cache');
    document.getElementById('reunionCompteRendu').focus();
}

document.getElementById('annulerReunion').addEventListener('click', viderFormulaireReunion);

function validerEtape(id) {
    if (!confirm('Valider cette étape ? La validation est définitive.')) return;
    executer(async () => {
        await appelerApi('/api/enseignant/etapes/' + id + '/valider', 'PUT');
        await chargerSuivi(suiviCourant.stage.id);
    }, 'Étape validée.');
}

function supprimerReunion(id) {
    if (!confirm('Supprimer cette réunion ?')) return;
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
