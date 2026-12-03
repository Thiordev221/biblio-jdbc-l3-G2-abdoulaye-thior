package sn.isi.biblio.service.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class LoanServiceImpl implements LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_DURATION_DAYS = 14;
    private static final int PENALTY_PER_DAY = 100;

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final StudentDao studentDao;

    public LoanServiceImpl(
            LoanDao loanDao,
            BookDao bookDao,
            StudentDao studentDao
    ) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.studentDao = studentDao;
    }

    @Override
    public void borrowBook(int studentId, int bookId) {

        try (Connection connection = DataBaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // 1. Verrouiller et vérifier l'étudiant
                studentDao.findByIdForUpdate(connection, studentId)
                        .orElseThrow(() ->
                                new BusinessRuleException("Étudiant introuvable.")
                        );

                // 2. Vérifier le livre
                Book book = bookDao.findById(bookId)
                        .orElseThrow(() ->
                                new BusinessRuleException("Livre introuvable.")
                        );

                // 3. Vérifier les emprunts actifs
                List<Loan> activeLoans =
                        loanDao.findActiveLoansByStudent(connection, studentId);

                if (activeLoans.size() >= MAX_ACTIVE_LOANS) {
                    throw new BusinessRuleException(
                            "L'étudiant a déjà atteint la limite de trois emprunts."
                    );
                }

                // 4. Vérifier les retards
                if (loanDao.hasOverdueLoan(connection, studentId)) {
                    throw new BusinessRuleException(
                            "L'étudiant possède un emprunt en retard."
                    );
                }

                // 5. Créer l'emprunt
                LocalDate loanDate = LocalDate.now();
                LocalDate dueDate = loanDate.plusDays(LOAN_DURATION_DAYS);

                Loan loan = new Loan(
                        studentId,
                        bookId,
                        loanDate,
                        dueDate
                );

                loanDao.save(connection, loan);

                // 6. Décrémenter le stock
                boolean updated = bookDao.updateAvailableCopies(
                        connection,
                        bookId,
                        -1
                );

                if (!updated) {
                    throw new BusinessRuleException(
                            "Aucun exemplaire disponible pour ce livre."
                    );
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'emprunt.", e);
        }
    }

    @Override
    public void returnBook(int loanId) {

        try (Connection connection = DataBaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // 1. Récupérer et verrouiller l'emprunt
                Loan loan = loanDao.findByIdForUpdate(connection, loanId)
                        .orElseThrow(() ->
                                new BusinessRuleException("Emprunt introuvable.")
                        );

                // 2. Vérifier que l'emprunt est actif
                if (loan.getReturnDate() != null) {
                    throw new BusinessRuleException(
                            "Cet emprunt a déjà été retourné."
                    );
                }

                LocalDate returnDate = LocalDate.now();

                // 3. Calculer la pénalité
                long lateDays = Math.max(
                        0,
                        ChronoUnit.DAYS.between(loan.getDueDate(), returnDate)
                );

                int penalty = Math.toIntExact(
                        lateDays * PENALTY_PER_DAY
                );

                // 4. Enregistrer le retour
                boolean updated = loanDao.updateReturn(
                        connection,
                        loanId,
                        returnDate,
                        penalty
                );

                if (!updated) {
                    throw new BusinessRuleException(
                            "Impossible d'enregistrer le retour."
                    );
                }

                // 5. Réapprovisionner le stock
                boolean stockUpdated = bookDao.updateAvailableCopies(
                        connection,
                        loan.getBookId(),
                        1
                );

                if (!stockUpdated) {
                    throw new DaoException(
                            "Impossible de mettre à jour le stock."
                    );
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du retour du livre.", e);
        }
    }

    @Override
    public Optional<Loan> getLoanById(int loanId) {
        return loanDao.findById(loanId);
    }

    @Override
    public List<Loan> getLoansByStudent(int studentId) {
        return loanDao.findByStudent(studentId);
    }

    @Override
    public List<Loan> getActiveLoansByStudent(int studentId) {
        try(Connection connection  = DataBaseConnection.getConnection()){
            return loanDao.findActiveLoansByStudent(connection, studentId);
        }catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des emprunts actifs.", e);
        }
    }

    @Override
    public List<Loan> getOverdueLoans() {
        return loanDao.findOverdueLoans();
    }

    @Override
    public List<Loan> getAllActiveLoans() {
        return loanDao.findAllActiveLoans();
    }
}
