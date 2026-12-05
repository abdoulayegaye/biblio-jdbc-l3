package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.StatRow;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            category.setId(JdbcUtils.generatedId(ps));
            return category;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer la catégorie", e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        return findOne("SELECT id, label FROM category WHERE id = ?", id);
    }

    @Override
    public Optional<Category> findByLabel(String label) {
        return findOne("SELECT id, label FROM category WHERE LOWER(label) = LOWER(?)", label);
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, label FROM category ORDER BY label";
        List<Category> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les catégories", e);
        }
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier la catégorie", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer la catégorie", e);
        }
    }

    @Override
    public int countBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les livres de la catégorie", e);
        }
    }

    @Override
    public List<StatRow> findAllWithBookCount() {
        String sql = """
                SELECT c.label, COUNT(b.id) AS book_count
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                GROUP BY c.id, c.label
                ORDER BY c.label""";
        List<StatRow> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new StatRow(rs.getString("label"), rs.getLong("book_count")));
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les catégories", e);
        }
    }

    private Optional<Category> findOne(String sql, Object param) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire la catégorie", e);
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("label"));
    }
}
