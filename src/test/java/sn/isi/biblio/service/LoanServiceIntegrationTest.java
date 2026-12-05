package sn.isi.biblio.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.impl.AuthorDaoImpl;
import sn.isi.biblio.dao.impl.BookDaoImpl;
import sn.isi.biblio.dao.impl.CategoryDaoImpl;
import sn.isi.biblio.dao.impl.LoanDaoImpl;
import sn.isi.biblio.dao.impl.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests d'intégration : ils utilisent la vraie base décrite dans db.properties.
 * Si la base n'est pas joignable, ils sont ignorés (pas en échec).
 * Chaque test crée ses propres données et les supprime ensuite.
 */
class LoanServiceIntegrationTest {

    private static boolean databaseAvailable;

    private final CategoryDaoImpl categoryDao = new CategoryDaoImpl();
    private final AuthorDaoImpl authorDao = new AuthorDaoImpl();
    private final BookDaoImpl bookDao = new BookDaoImpl();
    private final StudentDaoImpl studentDao = new StudentDaoImpl();
    private final LoanDaoImpl loanDao = new LoanDaoImpl();

    private LoanService loanService;
    private Category category;
    private Author author;
    private Student student;
    private String suffix;

    @BeforeAll
    static void checkDatabase() {
        try (Connection ignored = DatabaseConnection.getConnection()) {
            databaseAvailable = true;
        } catch (SQLException | RuntimeException e) {
            databaseAvailable = false;
        }
    }

    @BeforeEach
    void setUp() {
        assumeTrue(databaseAvailable, "Base de données non disponible : test ignoré");
        Clock fixed = Clock.fixed(LocalDate.of(2026, 12, 1).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        loanService = new LoanService(loanDao, bookDao, studentDao, fixed);

        suffix = String.valueOf(System.nanoTime() % 1_000_000_000L);
        category = categoryDao.save(new Category("TEST-" + suffix));
        author = authorDao.save(new Author("TestAuteur" + suffix, "Test", null));
        student = studentDao.save(new Student("T" + suffix, "Test", "Etudiant",
                "test" + suffix + "@example.sn", "Tests", "L3"));
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (!databaseAvailable) {
            return;
        }
        try (Connection cnx = DatabaseConnection.getConnection()) {
            exec(cnx, "DELETE FROM loan WHERE student_id = ?", student.getId());
            exec(cnx, "DELETE FROM book WHERE category_id = ?", category.getId());
            exec(cnx, "DELETE FROM student WHERE id = ?", student.getId());
            exec(cnx, "DELETE FROM author WHERE id = ?", author.getId());
            exec(cnx, "DELETE FROM category WHERE id = ?", category.getId());
        }
    }

    private Book newBook(int copies) {
        return bookDao.save(new Book("T-" + suffix + "-" + System.nanoTime() % 100_000, "Livre test", 2026,
                null, 100, copies, category, author));
    }

    @Test
    void borrowDecrementsAvailableCopies() {
        Book book = newBook(2);

        Loan loan = loanService.borrowBook(student.getId(), book.getId());

        assertTrue(loan.getId() > 0);
        assertEquals(LocalDate.of(2026, 12, 15), loan.getDueDate());
        assertEquals(1, bookDao.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void borrowWithoutAvailableCopyIsRolledBack() {
        Book book = newBook(0);

        assertThrows(BusinessRuleException.class, () -> loanService.borrowBook(student.getId(), book.getId()));

        // L'INSERT dans loan a été annulé par le rollback : aucun emprunt n'existe
        assertEquals(0, loanDao.countByStudent(student.getId()));
        assertEquals(0, bookDao.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void fourthActiveLoanIsRefused() {
        Book book = newBook(10);
        for (int i = 0; i < LoanService.MAX_ACTIVE_LOANS; i++) {
            loanService.borrowBook(student.getId(), book.getId());
        }

        assertThrows(BusinessRuleException.class, () -> loanService.borrowBook(student.getId(), book.getId()));
        assertEquals(10 - LoanService.MAX_ACTIVE_LOANS,
                bookDao.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void returnRestoresStockAndComputesPenalty() {
        Book book = newBook(1);
        Loan loan = loanService.borrowBook(student.getId(), book.getId());

        // Le livre est rendu 20 jours plus tard : 6 jours de retard
        Clock later = Clock.fixed(LocalDate.of(2026, 12, 21).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        LoanService laterService = new LoanService(loanDao, bookDao, studentDao, later);
        Loan returned = laterService.returnBook(loan.getId());

        assertFalse(returned.isActive());
        assertEquals(600, returned.getPenalty());
        assertEquals(1, bookDao.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void studentWithOverdueLoanCannotBorrow() {
        Book book = newBook(5);
        loanService.borrowBook(student.getId(), book.getId());

        // Un mois plus tard, le premier emprunt est en retard
        Clock later = Clock.fixed(LocalDate.of(2027, 1, 5).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        LoanService laterService = new LoanService(loanDao, bookDao, studentDao, later);

        assertThrows(BusinessRuleException.class, () -> laterService.borrowBook(student.getId(), book.getId()));
    }

    private static void exec(Connection cnx, String sql, int id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
