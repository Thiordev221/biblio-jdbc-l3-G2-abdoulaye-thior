package sn.isi.biblio.dao;

import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.util.Optional;

public interface StudentDao extends GenericDao<Student, Integer> {

    Optional<Student> findByStudentNumber(String studentNumber);

    Optional<Student> findByEmail(String email);

    Optional<Student> findByIdForUpdate(Connection connection, Integer id);
}
