package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    private static final String SELECT = "SELECT id, last_name, first_name, nationality FROM author";

    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.executeUpdate();
            author.setId(JdbcUtils.generatedId(ps));
            return author;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'auteur", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = SELECT + " WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'auteur", e);
        }
    }

    @Override
    public List<Author> findAll() {
        return findList(SELECT + " ORDER BY last_name, first_name");
    }

    @Override
    public List<Author> findByName(String keyword) {
        String sql = SELECT + " WHERE LOWER(last_name) LIKE ? OR LOWER(first_name) LIKE ? ORDER BY last_name, first_name";
        String pattern = JdbcUtils.likePattern(keyword);
        return findList(sql, pattern, pattern);
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'auteur", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM author WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'auteur", e);
        }
    }

    @Override
    public int countBooks(int authorId) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM book WHERE author_id = ?")) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les livres de l'auteur", e);
        }
    }

    private List<Author> findList(String sql, String... params) {
        List<Author> result = new ArrayList<>();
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
            throw new DaoException("Impossible de lister les auteurs", e);
        }
    }

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("nationality"));
    }
}
