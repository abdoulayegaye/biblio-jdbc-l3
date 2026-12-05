package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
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

    // ---- Méthodes utilisées dans une transaction : la connexion est fournie par le service ----

    Optional<Book> findById(Connection cnx, int bookId);

    /** Retire un exemplaire du stock disponible. Renvoie false s'il n'y en a plus. */
    boolean decrementAvailableCopies(Connection cnx, int bookId);

    /** Remet un exemplaire dans le stock disponible. */
    boolean incrementAvailableCopies(Connection cnx, int bookId);
}
