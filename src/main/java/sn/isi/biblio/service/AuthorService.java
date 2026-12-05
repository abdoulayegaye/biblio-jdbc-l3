package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public class AuthorService {

    private final AuthorDao authorDao;
    private final BookDao bookDao;

    public AuthorService(AuthorDao authorDao, BookDao bookDao) {
        this.authorDao = authorDao;
        this.bookDao = bookDao;
    }

    public Author create(String lastName, String firstName, String nationality) {
        Author author = new Author(
                Validation.required(lastName, "nom"),
                Validation.optional(firstName),
                Validation.optional(nationality));
        return authorDao.save(author);
    }

    public void update(int id, String lastName, String firstName, String nationality) {
        Author author = get(id);
        author.setLastName(Validation.required(lastName, "nom"));
        author.setFirstName(Validation.optional(firstName));
        author.setNationality(Validation.optional(nationality));
        authorDao.update(author);
    }

    public void delete(int id) {
        get(id);
        int books = authorDao.countBooks(id);
        if (books > 0) {
            throw new BusinessRuleException("Suppression refusée : l'auteur a encore " + books + " livre(s) dans le fonds.");
        }
        authorDao.deleteById(id);
    }

    public Author get(int id) {
        return authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Aucun auteur avec l'id " + id + "."));
    }

    public List<Author> findAll() {
        return authorDao.findAll();
    }

    public List<Author> searchByName(String keyword) {
        return authorDao.findByName(Validation.required(keyword, "nom recherché"));
    }

    public List<Book> booksOf(int authorId) {
        get(authorId);
        return bookDao.findByAuthor(authorId);
    }
}
