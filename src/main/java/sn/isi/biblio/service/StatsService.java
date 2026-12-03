package sn.isi.biblio.service;

import sn.isi.biblio.model.statistics.CategoryLoanCount;
import sn.isi.biblio.model.statistics.TopBorrowedBook;
import sn.isi.biblio.model.statistics.TopStudent;

import java.util.List;

public interface StatsService {

    List<TopBorrowedBook> topBorrowedBooks(int limit);

    List<CategoryLoanCount> loansByCategory();

    List<TopStudent> topStudents(int limit);

    double occupancyRate();
}
