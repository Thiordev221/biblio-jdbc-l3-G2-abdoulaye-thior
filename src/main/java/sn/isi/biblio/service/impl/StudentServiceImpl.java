package sn.isi.biblio.service.impl;

import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

import java.util.List;
import java.util.Optional;

public class StudentServiceImpl implements StudentService {

    private final StudentDao studentDao;

    public StudentServiceImpl(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    @Override
    public Student createStudent(Student student) {
        validateStudent(student);

        // Vérifier l'unicité du numéro étudiant
        if (studentDao.findByStudentNumber(student.getStudentNumber()).isPresent()) {
            throw new BusinessRuleException(
                    "Ce numéro étudiant est déjà utilisé."
            );
        }

        // Vérifier l'unicité de l'adresse email
        if (studentDao.findByEmail(student.getEmail()).isPresent()) {
            throw new BusinessRuleException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        try {
            return studentDao.save(student);
        } catch (DaoException e) {
            if (DatabaseErrorHandler.hasSqlState(e, "23505")) {
                throw new BusinessRuleException(
                        "Le numéro étudiant ou l'adresse email existe déjà."
                );
            }

            throw e;
        }
    }

    @Override
    public Optional<Student> getStudentById(int id) {
        return studentDao.findById(id);
    }

    @Override
    public Optional<Student> getStudentByStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new BusinessRuleException(
                    "Le numéro étudiant est obligatoire."
            );
        }

        return studentDao.findByStudentNumber(studentNumber.trim());
    }

    @Override
    public Optional<Student> getStudentByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessRuleException(
                    "L'adresse email est obligatoire."
            );
        }

        return studentDao.findByEmail(email.trim());
    }

    @Override
    public List<Student> getAllStudents() {
        return studentDao.findAll();
    }

    @Override
    public boolean updateStudent(Student student) {
        validateStudent(student);

        // Vérifier l'existence de l'étudiant
        if (studentDao.findById(student.getId()).isEmpty()) {
            throw new BusinessRuleException("Étudiant introuvable.");
        }

        // Vérifier l'unicité du numéro étudiant
        Optional<Student> existingNumber =
                studentDao.findByStudentNumber(student.getStudentNumber());

        if (existingNumber.isPresent()
                && existingNumber.get().getId() != student.getId()) {
            throw new BusinessRuleException(
                    "Ce numéro étudiant est déjà utilisé."
            );
        }

        // Vérifier l'unicité de l'adresse email
        Optional<Student> existingEmail =
                studentDao.findByEmail(student.getEmail());

        if (existingEmail.isPresent()
                && existingEmail.get().getId() != student.getId()) {
            throw new BusinessRuleException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        try {
            return studentDao.update(student);
        } catch (DaoException e) {
            if (DatabaseErrorHandler.hasSqlState(e, "23505")) {
                throw new BusinessRuleException(
                        "Le numéro étudiant ou l'adresse email existe déjà."
                );
            }

            throw e;
        }
    }

    @Override
    public boolean deleteStudent(int id) {
        if (studentDao.findById(id).isEmpty()) {
            throw new BusinessRuleException("Étudiant introuvable.");
        }

        try {
            return studentDao.deleteById(id);
        } catch (DaoException e) {
            if (DatabaseErrorHandler.hasSqlState(e, "23503")) {
                throw new BusinessRuleException(
                        "Impossible de supprimer cet étudiant : "
                                + "il possède un ou plusieurs emprunts."
                );
            }

            throw e;
        }
    }

    private void validateStudent(Student student) {
        if (student == null) {
            throw new BusinessRuleException(
                    "Les informations de l'étudiant sont obligatoires."
            );
        }

        if (student.getId() < 0) {
            throw new BusinessRuleException(
                    "Identifiant étudiant invalide."
            );
        }

        if (student.getStudentNumber() == null
                || student.getStudentNumber().isBlank()) {
            throw new BusinessRuleException(
                    "Le numéro étudiant est obligatoire."
            );
        }

        if (student.getLastName() == null
                || student.getLastName().isBlank()) {
            throw new BusinessRuleException(
                    "Le nom de l'étudiant est obligatoire."
            );
        }

        if (student.getFirstName() == null
                || student.getFirstName().isBlank()) {
            throw new BusinessRuleException(
                    "Le prénom de l'étudiant est obligatoire."
            );
        }

        if (student.getEmail() == null
                || student.getEmail().isBlank()) {
            throw new BusinessRuleException(
                    "L'adresse email est obligatoire."
            );
        }

        if (!student.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new BusinessRuleException(
                    "L'adresse email est invalide."
            );
        }

        if (student.getProgram() == null
                || student.getProgram().isBlank()) {
            throw new BusinessRuleException(
                    "La filière de l'étudiant est obligatoire."
            );
        }

        if (student.getLevel() == null
                || !List.of("L1", "L2", "L3", "M1", "M2")
                .contains(student.getLevel().trim().toUpperCase())) {
            throw new BusinessRuleException(
                    "Le niveau doit être L1, L2, L3, M1 ou M2."
            );
        }

        // Normalisation des données
        student.setStudentNumber(student.getStudentNumber().trim());
        student.setLastName(student.getLastName().trim());
        student.setFirstName(student.getFirstName().trim());
        student.setEmail(student.getEmail().trim().toLowerCase());
        student.setProgram(student.getProgram().trim());
        student.setLevel(student.getLevel().trim().toUpperCase());
    }
}
