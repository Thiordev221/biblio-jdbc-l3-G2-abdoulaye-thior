package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private static final String INSERT_SQL = """
            INSERT INTO book (
                isbn, title, publication_year, publisher,
                page_count, total_copies, available_copies,
                category_id, author_id
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM book WHERE id = ?";

    private static final String FIND_ALL_SQL =
            "SELECT * FROM book ORDER BY id";

    private static final String UPDATE_SQL = """
            UPDATE book SET
                isbn = ?,
                title = ?,
                publication_year = ?,
                publisher = ?,
                page_count = ?,
                total_copies = ?,
                available_copies = ?,
                category_id = ?,
                author_id = ?
            WHERE id = ?
            """;

    private static final String DELETE_SQL = """
            DELETE FROM book
            WHERE id = ?
            AND NOT EXISTS (
                SELECT 1 FROM loan
                WHERE loan.book_id = book.id
                AND loan.return_date IS NULL
            )
            """;

    private static final String FIND_BY_TITLE_SQL =
            "SELECT * FROM book WHERE LOWER(title) LIKE LOWER(?)";

    private static final String FIND_BY_ISBN_SQL =
            "SELECT * FROM book WHERE isbn = ?";

    private static final String FIND_BY_AUTHOR_SQL =
            "SELECT * FROM book WHERE author_id = ?";

    private static final String FIND_BY_CATEGORY_SQL =
            "SELECT * FROM book WHERE category_id = ?";

    private static final String UPDATE_AVAILABLE_COPIES_SQL = """
    UPDATE book
    SET available_copies = available_copies + ?
    WHERE id = ?
    AND available_copies + ? >= 0
    AND available_copies + ? <= total_copies""";


    // INSERT
    @Override
    public Book save(Book book) {
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setBookParameters(statement, book);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DaoException("La création du livre a échoué.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    book.setId(generatedKeys.getInt(1));
                } else {
                    throw new DaoException(
                            "Impossible de récupérer l'identifiant du livre."
                    );
                }
            }

            return book;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création du livre.", e);
        }
    }


    // SELECT BY ID
    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_SQL)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du livre.", e);
        }
    }


    // SELECT ALL
    @Override
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                books.add(mapRow(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des livres.", e);
        }
    }


    // UPDATE
    @Override
    public boolean update(Book book) {
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_SQL)) {

            setBookParameters(statement, book);
            statement.setInt(10, book.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification du livre.", e);
        }
    }


    // DELETE
    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression du livre.", e);
        }
    }


    // SEARCH BY TITLE
    @Override
    public List<Book> findByTitle(String keyword) {
        List<Book> books = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_TITLE_SQL)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par titre.", e);
        }
    }


    // SEARCH BY ISBN
    @Override
    public Optional<Book> findByIsbn(String isbn) {
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ISBN_SQL)) {

            statement.setString(1, isbn);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par ISBN.", e);
        }
    }


    // SEARCH BY AUTHOR
    @Override
    public List<Book> findByAuthor(int authorId) {
        return findByForeignKey(FIND_BY_AUTHOR_SQL, authorId);
    }


    // SEARCH BY CATEGORY
    @Override
    public List<Book> findByCategory(int categoryId) {
        return findByForeignKey(FIND_BY_CATEGORY_SQL, categoryId);
    }

    @Override
    public boolean updateAvailableCopies(Connection connection, int bookId, int quantity) {

        try (PreparedStatement statement =
                     connection.prepareStatement(UPDATE_AVAILABLE_COPIES_SQL)) {

            statement.setInt(1, quantity);
            statement.setInt(2, bookId);
            statement.setInt(3, quantity);
            statement.setInt(4, quantity);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la mise à jour du stock du livre.", e
            );
        }
    }


    // GENERIC SEARCH BY FOREIGN KEY
    private List<Book> findByForeignKey(String sql, int id) {
        List<Book> books = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des livres.", e);
        }
    }

    @Override
    public Optional<Book> findByIdForUpdate(Connection connection, Integer id) {
        String sql = "SELECT * FROM book WHERE id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération du livre.", e);
        }
    }

    @Override
    public boolean update(Connection connection, Book book) {
        String sql = """
        UPDATE book
        SET isbn = ?,
            title = ?,
            publication_year = ?,
            publisher = ?,
            page_count = ?,
            total_copies = ?,
            available_copies = ?,
            category_id = ?,
            author_id = ?
        WHERE id = ?
        """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());

            if (book.getPublicationYear() != null) {
                statement.setInt(3, book.getPublicationYear());
            } else {
                statement.setNull(3, Types.INTEGER);
            }

            statement.setString(4, book.getPublisher());
            statement.setInt(5, book.getPageCount());
            statement.setInt(6, book.getTotalCopies());
            statement.setInt(7, book.getAvailableCopies());
            statement.setInt(8, book.getCategoryId());
            statement.setInt(9, book.getAuthorId());
            statement.setInt(10, book.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification du livre.", e);
        }
    }


    // MAP RESULTSET TO BOOK
    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();

        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));

        int publicationYear = rs.getInt("publication_year");
        book.setPublicationYear(
                rs.wasNull() ? null : publicationYear
        );

        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(rs.getInt("page_count"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setAuthorId(rs.getInt("author_id"));

        return book;
    }


    // SET INSERT / UPDATE PARAMETERS
    private void setBookParameters(
            PreparedStatement statement,
            Book book
    ) throws SQLException {

        statement.setString(1, book.getIsbn());
        statement.setString(2, book.getTitle());

        if (book.getPublicationYear() != null) {
            statement.setInt(3, book.getPublicationYear());
        } else {
            statement.setNull(3, Types.INTEGER);
        }

        statement.setString(4, book.getPublisher());
        statement.setInt(5, book.getPageCount());
        statement.setInt(6, book.getTotalCopies());
        statement.setInt(7, book.getAvailableCopies());
        statement.setInt(8, book.getCategoryId());
        statement.setInt(9, book.getAuthorId());
    }
}
