package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    private static final String INSERT_SQL = """
            INSERT INTO author (last_name, first_name, nationality)
            VALUES (?, ?, ?)
            """;

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM author WHERE id = ?";

    private static final String FIND_ALL_SQL =
            "SELECT * FROM author ORDER BY id";

    private static final String UPDATE_SQL = """
            UPDATE author
            SET last_name = ?, first_name = ?, nationality = ?
            WHERE id = ?
            """;

    private static final String DELETE_SQL =
            "DELETE FROM author WHERE id = ?";

    private static final String FIND_BY_NAME_SQL = """
            SELECT * FROM author
            WHERE LOWER(last_name) LIKE LOWER(?)
            OR LOWER(first_name) LIKE LOWER(?)
            """;

    private static final String FIND_BY_NATIONALITY_SQL =
            "SELECT * FROM author WHERE LOWER(nationality) = LOWER(?)";


    // INSERT
    @Override
    public Author save(Author author) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setAuthorParameters(statement, author);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DaoException("La création de l'auteur a échoué.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    author.setId(generatedKeys.getInt(1));
                } else {
                    throw new DaoException(
                            "Impossible de récupérer l'identifiant de l'auteur."
                    );
                }
            }

            return author;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création de l'auteur.", e);
        }
    }


    // FIND BY ID
    @Override
    public Optional<Author> findById(Integer id) {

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
            throw new DaoException("Erreur lors de la recherche de l'auteur.", e);
        }
    }


    // FIND ALL
    @Override
    public List<Author> findAll() {

        List<Author> authors = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                authors.add(mapRow(rs));
            }

            return authors;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des auteurs.", e);
        }
    }


    // UPDATE
    @Override
    public boolean update(Author author) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_SQL)) {

            setAuthorParameters(statement, author);
            statement.setInt(4, author.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'auteur.", e);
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
            throw new DaoException("Erreur lors de la suppression de l'auteur.", e);
        }
    }


    // FIND BY NAME
    @Override
    public List<Author> findByName(String name) {

        List<Author> authors = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_NAME_SQL)) {

            String keyword = "%" + name + "%";

            statement.setString(1, keyword);
            statement.setString(2, keyword);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }

            return authors;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par nom.", e);
        }
    }


    // FIND BY NATIONALITY
    @Override
    public List<Author> findByNationality(String nationality) {

        List<Author> authors = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_NATIONALITY_SQL)) {

            statement.setString(1, nationality);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }

            return authors;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche par nationalité.", e
            );
        }
    }


    // MAP RESULTSET TO AUTHOR
    private Author mapRow(ResultSet rs) throws SQLException {

        Author author = new Author();

        author.setId(rs.getInt("id"));
        author.setLastName(rs.getString("last_name"));
        author.setFirstName(rs.getString("first_name"));
        author.setNationality(rs.getString("nationality"));

        return author;
    }


    // SET PARAMETERS
    private void setAuthorParameters(
            PreparedStatement statement,
            Author author
    ) throws SQLException {

        statement.setString(1, author.getLastName());
        statement.setString(2, author.getFirstName());
        statement.setString(3, author.getNationality());
    }
}
