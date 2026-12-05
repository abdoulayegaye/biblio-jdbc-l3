package sn.isi.biblio.dao;

import java.util.List;

/** Statistiques calculées en SQL (GROUP BY, COUNT, JOIN). */
public interface StatsDao {

    List<StatRow> topBorrowedBooks(int limit);

    List<StatRow> loansByCategory();

    List<StatRow> topStudents(int limit);

    /** Pourcentage d'exemplaires actuellement empruntés. */
    double occupancyRate();
}
