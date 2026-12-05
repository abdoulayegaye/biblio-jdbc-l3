package sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;

/**
 * Contrat CRUD commun à tous les DAO.
 *
 * @param <T>  type de l'entité
 * @param <ID> type de l'identifiant
 */
public interface GenericDao<T, ID> {

    /** INSERT : renvoie l'entité avec son id généré. */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    /** UPDATE : renvoie true si une ligne a été modifiée. */
    boolean update(T entity);

    /** DELETE : renvoie true si une ligne a été supprimée. */
    boolean deleteById(ID id);
}
