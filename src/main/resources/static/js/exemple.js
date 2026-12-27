// Données d'exemple de la maquette.
// Ce fichier sera supprimé quand les pages appelleront l'API REST avec fetch.
const STAGES_EXEMPLE = [
    {
        id: 1, sujet: 'Application de gestion de stock', statut: 'EN_COURS',
        dateDebut: '2026-11-02', dateFin: '2027-01-29',
        etudiant: 'Sarra Exemple', classe: 'GL3', entreprise: 'Société Démo', encadrant: 'Mme Test',
        etapes: [
            { id: 1, ordre: 1, intitule: 'Cahier des charges', validee: true, dateValidation: '2026-11-13' },
            { id: 2, ordre: 2, intitule: 'Conception', validee: false, dateValidation: null },
            { id: 3, ordre: 3, intitule: 'Réalisation', validee: false, dateValidation: null },
            { id: 4, ordre: 4, intitule: 'Rapport final', validee: false, dateValidation: null }
        ],
        reunions: [
            { id: 1, dateHeure: '2026-11-10T10:00:00', sujet: 'Lancement du stage', compteRendu: 'Objectifs validés' }
        ],
        observations: [
            { id: 1, date: '2026-11-13', type: 'OBSERVATION', contenu: 'Bon démarrage' },
            { id: 2, date: '2026-11-20', type: 'RECOMMANDATION', contenu: 'Ajouter un diagramme de séquence' }
        ],
        avancements: [
            { id: 1, date: '2026-11-18', pourcentage: 30, description: 'Diagrammes de classes terminés' }
        ],
        livrables: [
            { id: 1, titre: 'Cahier des charges', lien: 'https://example.com/cahier.pdf', dateDepot: '2026-11-12' }
        ]
    },
    {
        id: 2, sujet: 'Site vitrine', statut: 'PREVU',
        dateDebut: '2027-02-01', dateFin: '2027-04-30',
        etudiant: 'Karim Exemple', classe: 'GL3', entreprise: 'Agence Démo', encadrant: 'Mme Test',
        etapes: [], reunions: [], observations: [], avancements: [], livrables: []
    }
];
