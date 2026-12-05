package sn.isi.biblio.dao;

/** Une ligne de statistique : un libellé et une valeur (ex. catégorie + nombre de livres). */
public record StatRow(String label, long value) {
}
