package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends GenericDao<Category, Integer> {

    Optional<Category> findByLabel(String label);

    /** Nombre de livres rattachés à la catégorie. */
    int countBooks(int categoryId);

    /** Toutes les catégories avec leur nombre de livres (GROUP BY). */
    List<StatRow> findAllWithBookCount();
}
