package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Emprunts et retours.
 * Chaque opération touche deux tables (loan + book) : elle se fait dans UNE transaction,
 * avec la même Connection passée à tous les DAO.
 */
public class LoanService {

    public static final int MAX_ACTIVE_LOANS = 3;

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final StudentDao studentDao;
    private final Clock clock;

    public LoanService(LoanDao loanDao, BookDao bookDao, StudentDao studentDao) {
        this(loanDao, bookDao, studentDao, Clock.systemDefaultZone());
    }

    /** Le Clock permet de simuler une autre date dans les tests. */
    public LoanService(LoanDao loanDao, BookDao bookDao, StudentDao studentDao, Clock clock) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.studentDao = studentDao;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /** Enregistre un emprunt : vérifie les règles, crée l'emprunt, décrémente le stock. */
    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Student student = studentDao.findById(cnx, studentId)
                        .orElseThrow(() -> new BusinessRuleException("Aucun étudiant avec l'id " + studentId + "."));
                Book book = bookDao.findById(cnx, bookId)
                        .orElseThrow(() -> new BusinessRuleException("Aucun livre avec l'id " + bookId + "."));

                checkBusinessRules(cnx, student);

                Loan loan = loanDao.save(cnx, new Loan(student, book, today()));

                // Si plus aucun exemplaire n'est disponible, l'UPDATE ne touche aucune ligne :
                // on lève une exception et le rollback annule aussi l'INSERT ci-dessus.
                if (!bookDao.decrementAvailableCopies(cnx, bookId)) {
                    throw new BusinessRuleException("Aucun exemplaire de « " + book.getTitle() + " » n'est disponible.");
                }

                cnx.commit();
                return loan;
            } catch (RuntimeException ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        }
    }

    /** Enregistre un retour : date de retour, pénalité éventuelle, réincrémentation du stock. */
    public Loan returnBook(int loanId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Aucun emprunt avec l'id " + loanId + "."));
                if (!loan.isActive()) {
                    throw new BusinessRuleException("Cet emprunt a déjà été rendu le " + loan.getReturnDate() + ".");
                }

                LocalDate returnDate = today();
                int penalty = loan.computePenalty(returnDate);

                loanDao.markReturned(cnx, loanId, returnDate, penalty);
                if (!bookDao.incrementAvailableCopies(cnx, loan.getBook().getId())) {
                    throw new BusinessRuleException("Stock incohérent pour le livre #" + loan.getBook().getId() + ".");
                }

                cnx.commit();
                loan.setReturnDate(returnDate);
                loan.setPenalty(penalty);
                return loan;
            } catch (RuntimeException ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        }
    }

    public List<Loan> activeLoans() {
        return loanDao.findActive();
    }

    public List<Loan> overdueLoans() {
        return loanDao.findOverdue(today());
    }

    public List<Loan> historyOf(int studentId) {
        return loanDao.findByStudent(studentId);
    }

    /** Règles : moins de 3 emprunts en cours, aucun emprunt en retard. */
    private void checkBusinessRules(Connection cnx, Student student) {
        int active = loanDao.countActiveByStudent(cnx, student.getId());
        if (active >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException(student.getFullName() + " a déjà " + active
                    + " emprunts en cours (maximum " + MAX_ACTIVE_LOANS + ").");
        }
        int overdue = loanDao.countOverdueByStudent(cnx, student.getId(), today());
        if (overdue > 0) {
            throw new BusinessRuleException(student.getFullName() + " a " + overdue
                    + " emprunt(s) en retard : il doit d'abord les rendre.");
        }
    }
}
