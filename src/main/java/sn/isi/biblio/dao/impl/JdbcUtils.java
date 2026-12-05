package sn.isi.biblio.dao.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;

/** Petites aides JDBC partagées par les DAO (valeurs NULL, clés générées, LIKE). */
final class JdbcUtils {

    private JdbcUtils() {
    }

    static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    static void setNullableDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setObject(index, value);
        }
    }

    static Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    static LocalDate getDate(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, LocalDate.class);
    }

    /** Récupère l'id généré par un INSERT préparé avec RETURN_GENERATED_KEYS. */
    static int generatedId(Statement st) throws SQLException {
        try (ResultSet keys = st.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("Aucun identifiant généré");
            }
            return keys.getInt(1);
        }
    }

    /** "java" -> "%java%" pour un LIKE partiel (combiné avec LOWER côté SQL). */
    static String likePattern(String keyword) {
        return "%" + keyword.trim().toLowerCase() + "%";
    }
}
