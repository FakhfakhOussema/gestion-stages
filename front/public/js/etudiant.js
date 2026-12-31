async function chargerStage() {
    afficherSuivi(await appelerApi('/api/etudiant/stage'));
}

function afficherSuivi(suivi) {
    document.getElementById('contenu').classList.remove('cache');
    afficherResume(suivi, 'Encadrant', suivi.stage.encadrant || 'non affecté');
    // placer le curseur sur le dernier avancement déclaré
    choisirPourcentage(suivi.avancements.length ? suivi.avancements[0].pourcentage : 0);

    afficherListe('etapes', suivi.etapes, e => modeleEtape(e), 'Aucune étape.');
    afficherListe('reunions', suivi.reunions, r => modeleReunion(r), 'Aucune réunion.');
    afficherListe('observations', suivi.observations, modeleObservation, 'Aucune observation.');
    afficherListe('avancements', suivi.avancements, modeleAvancement, 'Aucun avancement déclaré.');
    afficherListe('livrables', suivi.livrables, modeleLivrable, 'Aucun livrable déposé.');
}

function choisirPourcentage(valeur) {
    document.getElementById('avancementPourcentage').value = valeur;
    document.getElementById('valeurPourcentage').textContent = document.getElementById('avancementPourcentage').value;
}

document.getElementById('avancementPourcentage').addEventListener('input', e => choisirPourcentage(e.target.value));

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
