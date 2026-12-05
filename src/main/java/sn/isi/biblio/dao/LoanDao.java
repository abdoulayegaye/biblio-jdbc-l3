package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {

    List<Loan> findActive();

    List<Loan> findOverdue(LocalDate today);

    List<Loan> findByStudent(int studentId);

    int countActiveByBook(int bookId);

    int countByStudent(int studentId);

    // ---- Méthodes utilisées dans une transaction ----

    Loan save(Connection cnx, Loan loan);

    Optional<Loan> findById(Connection cnx, int loanId);

    int countActiveByStudent(Connection cnx, int studentId);

    int countOverdueByStudent(Connection cnx, int studentId, LocalDate today);

    boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty);
}
