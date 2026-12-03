package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {

    // Emprunts actuellement actifs d'un étudiant
    List<Loan> findActiveLoansByStudent(
            Connection connection,
            int studentId
    );

    //Emprunts en retard
    boolean hasOverdueLoan(Connection connection, int studentId);

    // Emprunts actuellement en retard
    List<Loan> findOverdueLoans();

    // Historique des emprunts d'un étudiant
    List<Loan> findByStudent(int studentId);

    // Tous les emprunts actifs
    List<Loan> findAllActiveLoans();

    // Méthodes utilisées dans les transactions
    Loan save(Connection connection, Loan loan);

    boolean updateReturn(
            Connection connection,
            int loanId,
            LocalDate returnDate,
            int penalty
    );

    Optional<Loan> findByIdForUpdate(Connection connection, Integer id);

    int countActiveLoansByBook(Connection connection, int bookId);
}

