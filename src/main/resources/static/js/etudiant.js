async function chargerStage() {
    afficherSuivi(await appelerApi('/api/etudiant/stage'));
}

function afficherSuivi(suivi) {
    const s = suivi.stage;
    document.getElementById('contenu').classList.remove('cache');
    document.getElementById('titre').textContent = s.sujet;
    document.getElementById('infos').textContent = s.entreprise + ', encadrant : ' + (s.encadrant || 'non affecté') + ', du '
        + formaterDate(s.dateDebut) + ' au ' + formaterDate(s.dateFin) + ' (' + s.statut + ')';

    afficherListe('etapes', suivi.etapes, e =>
        '<p' + (e.validee ? ' class="etape-validee"' : '') + '>' + e.ordre + '. ' + echapper(e.intitule)
        + (e.validee ? ' : validée le ' + formaterDate(e.dateValidation) : ' : en attente') + '</p>',
        'Aucune étape.');
    afficherListe('reunions', suivi.reunions, r =>
        '<p>' + formaterDate(r.dateHeure) + ' : ' + echapper(r.sujet)
        + '<br><small>' + echapper(r.compteRendu) + '</small></p>',
        'Aucune réunion.');
    afficherListe('observations', suivi.observations, modeleObservation, 'Aucune observation.');
    afficherListe('avancements', suivi.avancements, modeleAvancement, 'Aucun avancement déclaré.');
    afficherListe('livrables', suivi.livrables, modeleLivrable, 'Aucun livrable déposé.');
}

document.getElementById('formAvancement').addEventListener('submit', e => {
    e.preventDefault();
    const avancement = {
        pourcentage: Number(document.getElementById('avancementPourcentage').value),
        description: document.getElementById('avancementDescription').value
    };
    executer(async () => {
        await appelerApi('/api/etudiant/avancements', 'POST', avancement);
        document.getElementById('formAvancement').reset();
        await chargerStage();
    }, 'Avancement déclaré.');
});

document.getElementById('formLivrable').addEventListener('submit', e => {
    e.preventDefault();
    const livrable = {
        titre: document.getElementById('livrableTitre').value,
        lien: document.getElementById('livrableLien').value
    };
    executer(async () => {
        await appelerApi('/api/etudiant/livrables', 'POST', livrable);
        document.getElementById('formLivrable').reset();
        await chargerStage();
    }, 'Livrable déposé.');
});

executer(chargerStage);
