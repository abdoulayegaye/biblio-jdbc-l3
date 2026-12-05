package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatRow;
import sn.isi.biblio.dao.StatsDao;

import java.util.List;

public class StatsService {

    private final StatsDao statsDao;

    public StatsService(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    public List<StatRow> top5Books() {
        return statsDao.topBorrowedBooks(5);
    }

    public List<StatRow> loansByCategory() {
        return statsDao.loansByCategory();
    }

    public List<StatRow> top5Students() {
        return statsDao.topStudents(5);
    }

    public double occupancyRate() {
        return statsDao.occupancyRate();
    }
}
