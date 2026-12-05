package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String SELECT = """
            SELECT l.id, l.loan_date, l.due_date, l.return_date, l.penalty,
                   s.id AS student_id, s.student_number, s.last_name AS student_last_name,
                   s.first_name AS student_first_name, s.email, s.program, s.level,
                   b.id AS book_id, b.isbn, b.title
            FROM loan l
            JOIN student s ON s.id = l.student_id
            JOIN book b    ON b.id = l.book_id
            """;

    // ------------------------------------------------------------------ CRUD

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan loan) {
        String sql = """
                INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty)
                VALUES (?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            ps.setObject(3, loan.getLoanDate());
            ps.setObject(4, loan.getDueDate());
            JdbcUtils.setNullableDate(ps, 5, loan.getReturnDate());
            ps.setInt(6, loan.getPenalty());
            ps.executeUpdate();
            loan.setId(JdbcUtils.generatedId(ps));
            return loan;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int loanId) {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT + " WHERE l.id = ?")) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'emprunt", e);
        }
    }

    @Override
    public List<Loan> findAll() {
        return query(SELECT + " ORDER BY l.loan_date DESC, l.id DESC");
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET due_date = ?, return_date = ?, penalty = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setObject(1, loan.getDueDate());
            JdbcUtils.setNullableDate(ps, 2, loan.getReturnDate());
            ps.setInt(3, loan.getPenalty());
            ps.setInt(4, loan.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'emprunt", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM loan WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'emprunt", e);
        }
    }

    // ------------------------------------------------------------------ Requêtes métier

    @Override
    public List<Loan> findActive() {
        return query(SELECT + " WHERE l.return_date IS NULL ORDER BY l.due_date");
    }

    @Override
    public List<Loan> findOverdue(LocalDate today) {
        return query(SELECT + " WHERE l.return_date IS NULL AND l.due_date < ? ORDER BY l.due_date", today);
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        return query(SELECT + " WHERE l.student_id = ? ORDER BY l.loan_date DESC, l.id DESC", studentId);
    }

    @Override
    public int countActiveByBook(int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return count(cnx, "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL", bookId);
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les emprunts", e);
        }
    }

    @Override
    public int countByStudent(int studentId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ?", studentId);
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les emprunts", e);
        }
    }

    @Override
    public int countActiveByStudent(Connection cnx, int studentId) {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL", studentId);
    }

    @Override
    public int countOverdueByStudent(Connection cnx, int studentId, LocalDate today) {
        return count(cnx,
                "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL AND due_date < ?",
                studentId, today);
    }

    @Override
    public boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) {
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setObject(1, returnDate);
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer le retour", e);
        }
    }

    // ------------------------------------------------------------------ Outils

    private int count(Connection cnx, String sql, Object... params) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les emprunts", e);
        }
    }

    private List<Loan> query(String sql, Object... params) {
        List<Loan> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire les emprunts", e);
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Student student = new Student(
                rs.getString("student_number"),
                rs.getString("student_last_name"),
                rs.getString("student_first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level"));
        student.setId(rs.getInt("student_id"));

        Book book = new Book();
        book.setId(rs.getInt("book_id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));

        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setStudent(student);
        loan.setBook(book);
        loan.setLoanDate(JdbcUtils.getDate(rs, "loan_date"));
        loan.setDueDate(JdbcUtils.getDate(rs, "due_date"));
        loan.setReturnDate(JdbcUtils.getDate(rs, "return_date"));
        loan.setPenalty(rs.getInt("penalty"));
        return loan;
    }
}
