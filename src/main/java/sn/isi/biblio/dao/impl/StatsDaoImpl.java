package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.StatRow;
import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.exception.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Toutes les statistiques sont calculées par la base (GROUP BY / COUNT / JOIN), pas en Java. */
public class StatsDaoImpl implements StatsDao {

    @Override
    public List<StatRow> topBorrowedBooks(int limit) {
        String sql = """
                SELECT b.title AS label, COUNT(l.id) AS total
                FROM loan l
                JOIN book b ON b.id = l.book_id
                GROUP BY b.id, b.title
                ORDER BY total DESC, b.title
                LIMIT ?""";
        return rows(sql, limit);
    }

    @Override
    public List<StatRow> loansByCategory() {
        String sql = """
                SELECT c.label AS label, COUNT(l.id) AS total
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                LEFT JOIN loan l ON l.book_id = b.id
                GROUP BY c.id, c.label
                ORDER BY total DESC, c.label""";
        return rows(sql);
    }

    @Override
    public List<StatRow> topStudents(int limit) {
        String sql = """
                SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS total
                FROM loan l
                JOIN student s ON s.id = l.student_id
                GROUP BY s.id, s.first_name, s.last_name
                ORDER BY total DESC, s.last_name
                LIMIT ?""";
        return rows(sql, limit);
    }

    @Override
    public double occupancyRate() {
        String sql = """
                SELECT CASE WHEN SUM(total_copies) = 0 THEN 0
                            ELSE 100.0 * SUM(total_copies - available_copies) / SUM(total_copies)
                       END AS rate
                FROM book""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("rate") : 0;
        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer le taux d'occupation", e);
        }
    }

    private List<StatRow> rows(String sql, Object... params) {
        List<StatRow> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new StatRow(rs.getString("label"), rs.getLong("total")));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer la statistique", e);
        }
    }
}
