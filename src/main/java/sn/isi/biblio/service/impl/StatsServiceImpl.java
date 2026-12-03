package sn.isi.biblio.service.impl;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.statistics.CategoryLoanCount;
import sn.isi.biblio.model.statistics.TopBorrowedBook;
import sn.isi.biblio.model.statistics.TopStudent;
import sn.isi.biblio.service.StatsService;

import java.util.List;

public class StatsServiceImpl implements StatsService {

    private final StatsDao statsDao;

    public StatsServiceImpl(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    @Override
    public List<TopBorrowedBook> topBorrowedBooks(int limit) {
        validateLimit(limit);

        return statsDao.topBorrowedBooks(limit);
    }

    @Override
    public List<CategoryLoanCount> loansByCategory() {
        return statsDao.loansByCategory();
    }

    @Override
    public List<TopStudent> topStudents(int limit) {
        validateLimit(limit);

        return statsDao.topStudents(limit);
    }

    @Override
    public double occupancyRate() {
        return statsDao.occupancyRate();
    }

    private void validateLimit(int limit) {
        if (limit <= 0) {
            throw new BusinessRuleException(
                    "Le nombre de résultats doit être supérieur à zéro."
            );
        }
    }
}
