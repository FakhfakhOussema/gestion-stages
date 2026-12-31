package tn.iit.stages.repository;

// Résultat d'une statistique : un libellé et un nombre de stages
public interface Statistique {

	String getLibelle();

	long getTotal();
}
