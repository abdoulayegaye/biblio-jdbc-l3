package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByTitle(String keyword);

    List<Book> findByAuthor(int authorId);

    List<Book> findByCategory(int categoryId);

    /** Recherche sur titre, ISBN, nom d'auteur ou libellé de catégorie. */
    List<Book> search(String keyword);

    /** Pagination : page commence à 1. */
    List<Book> findPage(int page, int pageSize);

    int count();
}
