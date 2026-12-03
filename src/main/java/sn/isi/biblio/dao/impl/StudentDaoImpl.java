package sn.isi.biblio.dao.impl;

import sn.isi.biblio.config.DataBaseConnection;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String INSERT_SQL =
            "INSERT INTO student (student_number, last_name, first_name, email, program, level) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM student WHERE id = ?";

    private static final String FIND_ALL_SQL =
            "SELECT * FROM student ORDER BY id";

    private static final String UPDATE_SQL =
            "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, " +
                    "email = ?, program = ?, level = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM student WHERE id = ?";

    private static final String FIND_BY_STUDENT_NUMBER_SQL =
            "SELECT * FROM student WHERE student_number = ?";

    private static final String FIND_BY_EMAIL_SQL =
            "SELECT * FROM student WHERE LOWER(email) = LOWER(?)";


    @Override
    public Student save(Student student) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setStudentParameters(statement, student);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DaoException("La création de l'étudiant a échoué.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1));
                } else {
                    throw new DaoException(
                            "Impossible de récupérer l'identifiant de l'étudiant."
                    );
                }
            }

            return student;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la création de l'étudiant.", e);
        }
    }


    @Override
    public Optional<Student> findById(Integer id) {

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
            throw new DaoException("Erreur lors de la recherche de l'étudiant.", e);
        }
    }


    @Override
    public List<Student> findAll() {

        List<Student> students = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                students.add(mapRow(rs));
            }

            return students;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des étudiants.", e);
        }
    }


    @Override
    public boolean update(Student student) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            setStudentParameters(statement, student);
            statement.setInt(7, student.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'étudiant.", e);
        }
    }


    @Override
    public boolean deleteById(Integer id) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'étudiant.", e);
        }
    }


    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     FIND_BY_STUDENT_NUMBER_SQL)) {

            statement.setString(1, studentNumber);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche par numéro étudiant.", e
            );
        }
    }


    @Override
    public Optional<Student> findByEmail(String email) {

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_EMAIL_SQL)) {

            statement.setString(1, email);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche par adresse e-mail.", e
            );
        }
    }


    @Override
    public Optional<Student> findByIdForUpdate(Connection connection, Integer id) {

        String sql = "SELECT * FROM student WHERE id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération de l'étudiant.", e
            );
        }
    }


    private Student mapRow(ResultSet rs) throws SQLException {

        Student student = new Student();

        student.setId(rs.getInt("id"));
        student.setStudentNumber(rs.getString("student_number"));
        student.setLastName(rs.getString("last_name"));
        student.setFirstName(rs.getString("first_name"));
        student.setEmail(rs.getString("email"));
        student.setProgram(rs.getString("program"));
        student.setLevel(rs.getString("level"));

        return student;
    }


    private void setStudentParameters(PreparedStatement statement, Student student)
            throws SQLException {

        statement.setString(1, student.getStudentNumber());
        statement.setString(2, student.getLastName());
        statement.setString(3, student.getFirstName());
        statement.setString(4, student.getEmail());
        statement.setString(5, student.getProgram());
        statement.setString(6, student.getLevel());
    }
}
