package tn.iit.stages.repository;

// Une ligne de statistiques : un libellé et un nombre de stages
public interface Statistique {

	String getLibelle();

	long getTotal();
}
