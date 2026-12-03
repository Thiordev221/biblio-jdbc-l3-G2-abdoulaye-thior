package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    private static final String INSERT_SQL =
            "INSERT INTO category (label) VALUES (?)";

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM category WHERE id = ?";

    private static final String FIND_ALL_SQL =
            "SELECT * FROM category ORDER BY id";

    private static final String UPDATE_SQL =
            "UPDATE category SET label = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM category WHERE id = ?";

    private static final String FIND_BY_LABEL_SQL =
            "SELECT * FROM category WHERE LOWER(label) = LOWER(?)";


    @Override
    public Category save(Category category) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, category.getLabel());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DaoException("La création de la catégorie a échoué.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getInt(1));
                } else {
                    throw new DaoException(
                            "Impossible de récupérer l'identifiant de la catégorie."
                    );
                }
            }

            return category;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création de la catégorie.", e);
        }
    }


    @Override
    public Optional<Category> findById(Integer id) {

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
            throw new DaoException("Erreur lors de la recherche de la catégorie.", e);
        }
    }


    @Override
    public List<Category> findAll() {

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                categories.add(mapRow(rs));
            }

            return categories;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des catégories.", e);
        }
    }


    @Override
    public boolean update(Category category) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setString(1, category.getLabel());
            statement.setInt(2, category.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de la catégorie.", e);
        }
    }


    @Override
    public boolean deleteById(Integer id) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de la catégorie.", e);
        }
    }


    @Override
    public Optional<Category> findByLabel(String label) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_LABEL_SQL)) {

            statement.setString(1, label);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de la catégorie par libellé.", e);
        }
    }


    private Category mapRow(ResultSet rs) throws SQLException {

        Category category = new Category();

        category.setId(rs.getInt("id"));
        category.setLabel(rs.getString("label"));

        return category;
    }
}
