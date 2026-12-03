package sn.isi.biblio.service;

import sn.isi.biblio.model.Loan;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface LoanService {

    void borrowBook(int studentId, int bookId);

    void returnBook(int loanId);

    Optional<Loan> getLoanById(int loanId);

    List<Loan> getLoansByStudent(int studentId);

    List<Loan> getActiveLoansByStudent(int studentId);

    List<Loan> getOverdueLoans();

    List<Loan> getAllActiveLoans() throws SQLException;
}
