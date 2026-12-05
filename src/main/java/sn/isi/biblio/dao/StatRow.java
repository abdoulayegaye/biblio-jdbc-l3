package sn.isi.biblio.dao;

/** Une ligne de statistique : un libellé et une valeur (ex. titre + nombre d'emprunts). */
public record StatRow(String label, long value) {
}
