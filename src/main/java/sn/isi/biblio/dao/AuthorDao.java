package sn.isi.biblio.dao;

import sn.isi.biblio.model.Author;

import java.util.List;

public interface AuthorDao extends GenericDao<Author, Integer> {

    /** Recherche partielle et insensible à la casse sur le nom ou le prénom. */
    List<Author> findByName(String keyword);

    int countBooks(int authorId);
}
