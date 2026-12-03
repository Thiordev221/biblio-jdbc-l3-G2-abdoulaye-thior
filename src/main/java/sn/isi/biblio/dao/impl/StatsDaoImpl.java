package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.statistics.CategoryLoanCount;
import sn.isi.biblio.model.statistics.TopBorrowedBook;
import sn.isi.biblio.model.statistics.TopStudent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    // 1. Les livres les plus empruntés
    @Override
    public List<TopBorrowedBook> topBorrowedBooks(int limit) {

        String sql = """
            SELECT
                b.title AS label,
                COUNT(l.id) AS total
            FROM book b
            JOIN loan l ON l.book_id = b.id
            GROUP BY b.id, b.title
            ORDER BY total DESC, b.title ASC
            LIMIT ?
            """;

        List<TopBorrowedBook> results = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    results.add(new TopBorrowedBook(
                            rs.getString("label"),
                            rs.getInt("total")
                    ));
                }
            }

            return results;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des livres les plus empruntés.",
                    e
            );
        }
    }

    // 2. Nombre d'emprunts par catégorie
    @Override
    public List<CategoryLoanCount> loansByCategory() {

        String sql = """
            SELECT
                c.label AS label,
                COUNT(l.id) AS total
            FROM category c
            LEFT JOIN book b ON b.category_id = c.id
            LEFT JOIN loan l ON l.book_id = b.id
            GROUP BY c.id, c.label
            ORDER BY total DESC, c.label ASC
            """;

        List<CategoryLoanCount> results = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                results.add(new CategoryLoanCount(
                        rs.getString("label"),
                        rs.getInt("total")
                ));
            }

            return results;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des emprunts par catégorie.",
                    e
            );
        }
    }

    // 3. Les étudiants les plus actifs
    @Override
    public List<TopStudent> topStudents(int limit) {

        String sql = """
            SELECT
                CONCAT(s.first_name, ' ', s.last_name) AS label,
                COUNT(l.id) AS total
            FROM student s
            JOIN loan l ON l.student_id = s.id
            GROUP BY s.id, s.first_name, s.last_name
            ORDER BY total DESC, s.last_name ASC
            LIMIT ?
            """;

        List<TopStudent> results = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    results.add(new TopStudent(
                            rs.getString("label"),
                            rs.getInt("total")
                    ));
                }
            }

            return results;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des étudiants les plus actifs.",
                    e
            );
        }
    }

    // 4. Taux d'occupation du fonds
    @Override
    public double occupancyRate() {

        String sql = """
            SELECT
                COALESCE(
                    SUM(total_copies - available_copies) * 100.0
                    / NULLIF(SUM(total_copies), 0),
                    0
                ) AS rate
            FROM book
            """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("rate");
            }

            return 0.0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors du calcul du taux d'occupation du fonds.",
                    e
            );
        }
    }
}
