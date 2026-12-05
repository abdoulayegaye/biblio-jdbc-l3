package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.util.List;

public class BookService {

    public static final int PAGE_SIZE = 10;

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuthorDao authorDao;
    private final LoanDao loanDao;

    public BookService(BookDao bookDao, CategoryDao categoryDao, AuthorDao authorDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.authorDao = authorDao;
        this.loanDao = loanDao;
    }

    public Book create(String isbn, String title, Integer publicationYear, String publisher, Integer pageCount,
                       int totalCopies, int categoryId, int authorId) {
        String cleanIsbn = Validation.required(isbn, "ISBN");
        if (bookDao.findByIsbn(cleanIsbn).isPresent()) {
            throw new BusinessRuleException("Un livre avec l'ISBN " + cleanIsbn + " existe déjà.");
        }
        checkNumbers(pageCount, totalCopies);
        Book book = new Book(cleanIsbn, Validation.required(title, "titre"), publicationYear,
                Validation.optional(publisher), pageCount, totalCopies,
                category(categoryId), author(authorId));
        return bookDao.save(book);
    }

    public void update(int id, String isbn, String title, Integer publicationYear, String publisher,
                       Integer pageCount, int totalCopies, int categoryId, int authorId) {
        Book book = get(id);
        String cleanIsbn = Validation.required(isbn, "ISBN");
        bookDao.findByIsbn(cleanIsbn)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessRuleException("Un autre livre utilise déjà l'ISBN " + cleanIsbn + ".");
                });
        checkNumbers(pageCount, totalCopies);

        // Les exemplaires actuellement empruntés restent empruntés : on recalcule le disponible.
        int borrowed = book.getTotalCopies() - book.getAvailableCopies();
        if (totalCopies < borrowed) {
            throw new BusinessRuleException("Impossible : " + borrowed + " exemplaire(s) sont actuellement empruntés.");
        }

        book.setIsbn(cleanIsbn);
        book.setTitle(Validation.required(title, "titre"));
        book.setPublicationYear(publicationYear);
        book.setPublisher(Validation.optional(publisher));
        book.setPageCount(pageCount);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(totalCopies - borrowed);
        book.setCategory(category(categoryId));
        book.setAuthor(author(authorId));
        bookDao.update(book);
    }

    public void delete(int id) {
        get(id);
        if (loanDao.countActiveByBook(id) > 0) {
            throw new BusinessRuleException("Suppression refusée : ce livre a un emprunt en cours.");
        }
        bookDao.deleteById(id);
    }

    public Book get(int id) {
        return bookDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Aucun livre avec l'id " + id + "."));
    }

    public List<Book> findAll() {
        return bookDao.findAll();
    }

    public List<Book> search(String keyword) {
        return bookDao.search(Validation.required(keyword, "mot-clé"));
    }

    public List<Book> byCategory(int categoryId) {
        category(categoryId);
        return bookDao.findByCategory(categoryId);
    }

    public List<Book> page(int page) {
        return bookDao.findPage(page, PAGE_SIZE);
    }

    public int pageCount() {
        int total = bookDao.count();
        return Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private void checkNumbers(Integer pageCount, int totalCopies) {
        if (pageCount != null && pageCount <= 0) {
            throw new BusinessRuleException("Le nombre de pages doit être positif.");
        }
        if (totalCopies < 0) {
            throw new BusinessRuleException("Le nombre d'exemplaires ne peut pas être négatif.");
        }
    }

    private Category category(int id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Aucune catégorie avec l'id " + id + "."));
    }

    private Author author(int id) {
        return authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Aucun auteur avec l'id " + id + "."));
    }
}
