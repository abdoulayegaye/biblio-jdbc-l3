package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    /** Une seule requête avec JOIN ramène le livre, sa catégorie et son auteur. */
    private static final String SELECT = """
            SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count,
                   b.total_copies, b.available_copies,
                   c.id AS category_id, c.label AS category_label,
                   a.id AS author_id, a.last_name AS author_last_name,
                   a.first_name AS author_first_name, a.nationality AS author_nationality
            FROM book b
            JOIN category c ON c.id = b.category_id
            JOIN author a   ON a.id = b.author_id
            """;

    private static final String ORDER = " ORDER BY b.title";

    @Override
    public Book save(Book book) {
        String sql = """
                INSERT INTO book (isbn, title, publication_year, publisher, page_count,
                                  total_copies, available_copies, category_id, author_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            JdbcUtils.setNullableInt(ps, 3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            JdbcUtils.setNullableInt(ps, 5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.executeUpdate();
            book.setId(JdbcUtils.generatedId(ps));
            return book;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer le livre", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire le livre", e);
        }
    }

    @Override
    public Optional<Book> findById(Connection cnx, int bookId) {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT + " WHERE b.id = ?")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire le livre", e);
        }
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        List<Book> books = query(SELECT + " WHERE b.isbn = ?", isbn);
        return books.isEmpty() ? Optional.empty() : Optional.of(books.get(0));
    }

    @Override
    public List<Book> findAll() {
        return query(SELECT + ORDER);
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        return query(SELECT + " WHERE LOWER(b.title) LIKE ?" + ORDER, JdbcUtils.likePattern(keyword));
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        return query(SELECT + " WHERE b.author_id = ?" + ORDER, authorId);
    }

    @Override
    public List<Book> findByCategory(int categoryId) {
        return query(SELECT + " WHERE b.category_id = ?" + ORDER, categoryId);
    }

    @Override
    public List<Book> search(String keyword) {
        String sql = SELECT + """
                 WHERE LOWER(b.title) LIKE ?
                    OR LOWER(b.isbn) LIKE ?
                    OR LOWER(a.last_name) LIKE ?
                    OR LOWER(a.first_name) LIKE ?
                    OR LOWER(c.label) LIKE ?""" + ORDER;
        String p = JdbcUtils.likePattern(keyword);
        return query(sql, p, p, p, p, p);
    }

    @Override
    public List<Book> findPage(int page, int pageSize) {
        int offset = (Math.max(page, 1) - 1) * pageSize;
        return query(SELECT + ORDER + " LIMIT ? OFFSET ?", pageSize, offset);
    }

    @Override
    public int count() {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM book");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les livres", e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = """
                UPDATE book
                SET isbn = ?, title = ?, publication_year = ?, publisher = ?, page_count = ?,
                    total_copies = ?, available_copies = ?, category_id = ?, author_id = ?
                WHERE id = ?""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            JdbcUtils.setNullableInt(ps, 3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            JdbcUtils.setNullableInt(ps, 5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier le livre", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM book WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer le livre", e);
        }
    }

    @Override
    public boolean decrementAvailableCopies(Connection cnx, int bookId) {
        // La condition "available_copies > 0" rend l'opération sûre même si deux emprunts arrivent en même temps
        String sql = "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de mettre à jour le stock", e);
        }
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies + 1 WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de mettre à jour le stock", e);
        }
    }

    /** Exécute un SELECT paramétré et transforme chaque ligne en Book. */
    private List<Book> query(String sql, Object... params) {
        List<Book> result = new ArrayList<>();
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
            throw new DaoException("Impossible de lire les livres", e);
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Category category = new Category(rs.getInt("category_id"), rs.getString("category_label"));
        Author author = new Author(
                rs.getInt("author_id"),
                rs.getString("author_last_name"),
                rs.getString("author_first_name"),
                rs.getString("author_nationality"));

        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setPublicationYear(JdbcUtils.getNullableInt(rs, "publication_year"));
        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(JdbcUtils.getNullableInt(rs, "page_count"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategory(category);
        book.setAuthor(author);
        return book;
    }
}
