package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String INSERT_SQL =
            "INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM loan WHERE id = ?";

    private static final String FIND_ALL_SQL =
            "SELECT * FROM loan ORDER BY id";

    private static final String UPDATE_SQL =
            "UPDATE loan SET student_id = ?, book_id = ?, loan_date = ?, " +
                    "due_date = ?, return_date = ?, penalty = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM loan WHERE id = ?";

    private static final String FIND_ACTIVE_BY_STUDENT_SQL =
            "SELECT * FROM loan WHERE student_id = ? AND return_date IS NULL";

    private static final String FIND_OVERDUE_SQL =
            "SELECT * FROM loan WHERE return_date IS NULL AND due_date < CURRENT_DATE";

    private static final String FIND_BY_STUDENT_SQL =
            "SELECT * FROM loan WHERE student_id = ? ORDER BY loan_date DESC";

    private static final String FIND_ALL_ACTIVE_SQL =
            "SELECT * FROM loan WHERE return_date IS NULL ORDER BY loan_date DESC";

    private static final String UPDATE_RETURN_SQL =
            "UPDATE loan " +
                    "SET return_date = ?, penalty = ? " +
                    "WHERE id = ? AND return_date IS NULL";


    @Override
    public Loan save(Loan loan) {

        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            setLoanParameters(statement, loan);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DaoException("La création de l'emprunt a échoué.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    loan.setId(generatedKeys.getInt(1));
                } else {
                    throw new DaoException(
                            "Impossible de récupérer l'identifiant de l'emprunt."
                    );
                }
            }

            return loan;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création de l'emprunt.", e);
        }
    }


    @Override
    public Optional<Loan> findById(Integer id) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'emprunt.", e);
        }
    }


    @Override
    public List<Loan> findAll() {

        List<Loan> loans = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                loans.add(mapRow(rs));
            }

            return loans;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des emprunts.", e);
        }
    }


    @Override
    public boolean update(Loan loan) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            setLoanParameters(statement, loan);
            statement.setInt(7, loan.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'emprunt.", e);
        }
    }


    @Override
    public boolean deleteById(Integer id) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'emprunt.", e);
        }
    }


    @Override
    public List<Loan> findActiveLoansByStudent(
            Connection connection,
            int studentId
    ) {
        String sql = """
            SELECT *
            FROM loan
            WHERE student_id = ?
            AND return_date IS NULL
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                List<Loan> loans = new ArrayList<>();

                while (resultSet.next()) {
                    loans.add(mapRow(resultSet));
                }

                return loans;
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des emprunts actifs de l'étudiant.",
                    e
            );
        }
    }


    @Override
    public boolean hasOverdueLoan(Connection connection, int studentId) {

        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM loan
                WHERE student_id = ?
                AND return_date IS NULL
                AND due_date < CURRENT_DATE
            )
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getBoolean(1);
                }

                return false;
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la vérification des emprunts en retard.",
                    e
            );
        }
    }

    @Override
    public List<Loan> findOverdueLoans() {

        return findByQuery(FIND_OVERDUE_SQL);
    }


    @Override
    public List<Loan> findByStudent(int studentId) {

        return findByQuery(FIND_BY_STUDENT_SQL, studentId);
    }


    @Override
    public List<Loan> findAllActiveLoans() {

        return findByQuery(FIND_ALL_ACTIVE_SQL);
    }

    @Override
    public Loan save(Connection connection, Loan loan) {

        try (PreparedStatement statement = connection.prepareStatement(
                INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setLoanParameters(statement, loan);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DaoException("La création de l'emprunt a échoué.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    loan.setId(generatedKeys.getInt(1));
                } else {
                    throw new DaoException(
                            "Impossible de récupérer l'identifiant de l'emprunt."
                    );
                }
            }

            return loan;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création de l'emprunt.", e);
        }
    }

    @Override
    public boolean updateReturn(
            Connection connection,
            int loanId,
            LocalDate returnDate,
            int penalty
    ) {

        try (PreparedStatement statement =
                     connection.prepareStatement(UPDATE_RETURN_SQL)) {

            statement.setDate(1, Date.valueOf(returnDate));
            statement.setInt(2, penalty);
            statement.setInt(3, loanId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de l'enregistrement du retour du livre.", e
            );
        }
    }

    @Override
    public Optional<Loan> findByIdForUpdate(Connection connection, Integer id) {

        String sql = "SELECT * FROM loan WHERE id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'emprunt.", e);
        }
    }


    private List<Loan> findByQuery(String sql, Object... parameters) {

        List<Loan> loans = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }

            return loans;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des emprunts.", e);
        }
    }

    @Override
    public int countActiveLoansByBook(Connection connection, int bookId) {
        String sql = """
        SELECT COUNT(*)
        FROM loan
        WHERE book_id = ?
        AND return_date IS NULL
        """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors du comptage des emprunts actifs du livre.", e
            );
        }
    }


    private Loan mapRow(ResultSet rs) throws SQLException {

        Loan loan = new Loan();

        loan.setId(rs.getInt("id"));
        loan.setStudentId(rs.getInt("student_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setLoanDate(rs.getDate("loan_date").toLocalDate());
        loan.setDueDate(rs.getDate("due_date").toLocalDate());

        Date returnDate = rs.getDate("return_date");

        loan.setReturnDate(
                returnDate != null ? returnDate.toLocalDate() : null
        );

        loan.setPenalty(rs.getInt("penalty"));

        return loan;
    }


    private void setLoanParameters(PreparedStatement statement, Loan loan)
            throws SQLException {

        statement.setInt(1, loan.getStudentId());
        statement.setInt(2, loan.getBookId());
        statement.setDate(3, Date.valueOf(loan.getLoanDate()));
        statement.setDate(4, Date.valueOf(loan.getDueDate()));

        if (loan.getReturnDate() != null) {
            statement.setDate(5, Date.valueOf(loan.getReturnDate()));
        } else {
            statement.setNull(5, Types.DATE);
        }

        statement.setInt(6, loan.getPenalty());
    }
}
