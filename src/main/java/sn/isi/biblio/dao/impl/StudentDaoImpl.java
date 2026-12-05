package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String SELECT =
            "SELECT id, student_number, last_name, first_name, email, program, level FROM student";

    @Override
    public Student save(Student s) {
        String sql = """
                INSERT INTO student (student_number, last_name, first_name, email, program, level)
                VALUES (?, ?, ?, ?, ?, ?)""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, s);
            ps.executeUpdate();
            s.setId(JdbcUtils.generatedId(ps));
            return s;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'étudiant", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'étudiant", e);
        }
    }

    @Override
    public Optional<Student> findById(Connection cnx, int studentId) {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'étudiant", e);
        }
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        List<Student> list = query(SELECT + " WHERE LOWER(student_number) = LOWER(?)", studentNumber);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<Student> findAll() {
        return query(SELECT + " ORDER BY last_name, first_name");
    }

    @Override
    public List<Student> findByName(String keyword) {
        String p = JdbcUtils.likePattern(keyword);
        return query(SELECT + " WHERE LOWER(last_name) LIKE ? OR LOWER(first_name) LIKE ? ORDER BY last_name, first_name", p, p);
    }

    @Override
    public boolean update(Student s) {
        String sql = """
                UPDATE student
                SET student_number = ?, last_name = ?, first_name = ?, email = ?, program = ?, level = ?
                WHERE id = ?""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            fill(ps, s);
            ps.setInt(7, s.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'étudiant", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM student WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'étudiant", e);
        }
    }

    private void fill(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getStudentNumber());
        ps.setString(2, s.getLastName());
        ps.setString(3, s.getFirstName());
        ps.setString(4, s.getEmail());
        ps.setString(5, s.getProgram());
        ps.setString(6, s.getLevel());
    }

    private List<Student> query(String sql, String... params) {
        List<Student> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire les étudiants", e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student(
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level"));
        s.setId(rs.getInt("id"));
        return s;
    }
}
