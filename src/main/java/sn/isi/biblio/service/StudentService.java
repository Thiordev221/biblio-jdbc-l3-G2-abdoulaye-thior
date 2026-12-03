package sn.isi.biblio.service;

import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentService {

    Student createStudent(Student student);

    Optional<Student> getStudentById(int id);

    Optional<Student> getStudentByStudentNumber(String studentNumber);

    Optional<Student> getStudentByEmail(String email);

    List<Student> getAllStudents();

    boolean updateStudent(Student student);

    boolean deleteStudent(int id);
}
