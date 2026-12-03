package sn.isi.biblio.dao;

import sn.isi.biblio.model.statistics.CategoryLoanCount;
import sn.isi.biblio.model.statistics.TopBorrowedBook;
import sn.isi.biblio.model.statistics.TopStudent;

import java.util.List;

public interface StatsDao {

    // Les 5 livres les plus empruntés
    List<TopBorrowedBook> topBorrowedBooks(int limit);

    // Nombre d'emprunts par catégorie
    List<CategoryLoanCount> loansByCategory();

    // Les 5 étudiants les plus actifs
    List<TopStudent> topStudents(int limit);

    // Taux d'occupation du fonds
    double occupancyRate();
}
