package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

import java.util.List;
import java.util.Optional;

public class StudentMenu {

    private final InputHelper input;
    private final StudentService studentService;

    public StudentMenu(InputHelper input, StudentService studentService) {
        this.input = input;
        this.studentService = studentService;
    }

    public void show() {
        int choice;

        do {
            System.out.println("\n========== GESTION DES ÉTUDIANTS ==========");
            System.out.println("1. Ajouter un étudiant");
            System.out.println("2. Rechercher par ID");
            System.out.println("3. Rechercher par numéro étudiant");
            System.out.println("4. Rechercher par email");
            System.out.println("5. Afficher tous les étudiants");
            System.out.println("6. Modifier un étudiant");
            System.out.println("7. Supprimer un étudiant");
            System.out.println("0. Retour");
            System.out.println("===========================================");

            choice = input.readInt("Votre choix : ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> findById();
                case 3 -> findByStudentNumber();
                case 4 -> findByEmail();
                case 5 -> findAll();
                case 6 -> updateStudent();
                case 7 -> deleteStudent();
                case 0 -> System.out.println("Retour au menu principal...");
                default -> System.out.println("Choix invalide.");
            }

        } while (choice != 0);
    }

    private void addStudent() {
        try {
            System.out.println("\n--- Ajouter un étudiant ---");

            String studentNumber =
                    input.readNonEmptyString("Numéro étudiant : ");

            String lastName =
                    input.readNonEmptyString("Nom : ");

            String firstName =
                    input.readNonEmptyString("Prénom : ");

            String email =
                    input.readNonEmptyString("Email : ");

            String program =
                    input.readNonEmptyString("Programme : ");

            String level =
                    input.readNonEmptyString("Niveau (L1, L2, L3, M1, M2) : ");

            Student student = new Student(
                    studentNumber,
                    lastName,
                    firstName,
                    email,
                    program,
                    level
            );

            Student savedStudent = studentService.createStudent(student);

            System.out.println("Étudiant ajouté avec succès !");
            displayStudent(savedStudent);

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void findById() {
        try {
            int id = input.readPositiveInt("ID de l'étudiant : ");

            Optional<Student> student = studentService.getStudentById(id);

            if (student.isPresent()) {
                displayStudent(student.get());
            } else {
                System.out.println("Aucun étudiant trouvé avec cet ID.");
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void findByStudentNumber() {
        try {
            String studentNumber =
                    input.readNonEmptyString("Numéro étudiant : ");

            Optional<Student> student =
                    studentService.getStudentByStudentNumber(studentNumber);

            if (student.isPresent()) {
                displayStudent(student.get());
            } else {
                System.out.println("Aucun étudiant trouvé avec ce numéro.");
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void findByEmail() {
        try {
            String email = input.readNonEmptyString("Email : ");

            Optional<Student> student =
                    studentService.getStudentByEmail(email);

            if (student.isPresent()) {
                displayStudent(student.get());
            } else {
                System.out.println("Aucun étudiant trouvé avec cet email.");
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void findAll() {
        try {
            List<Student> students = studentService.getAllStudents();

            if (students.isEmpty()) {
                System.out.println("Aucun étudiant enregistré.");
            } else {
                students.forEach(this::displayStudent);
            }

        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void updateStudent() {
        try {
            int id = input.readPositiveInt("ID de l'étudiant à modifier : ");

            Optional<Student> existingStudent =
                    studentService.getStudentById(id);

            if (existingStudent.isEmpty()) {
                System.out.println("Aucun étudiant trouvé avec cet ID.");
                input.pause();
                return;
            }

            System.out.println("\n--- Nouvelles informations ---");

            String studentNumber =
                    input.readNonEmptyString("Numéro étudiant : ");

            String lastName =
                    input.readNonEmptyString("Nom : ");

            String firstName =
                    input.readNonEmptyString("Prénom : ");

            String email =
                    input.readNonEmptyString("Email : ");

            String program =
                    input.readNonEmptyString("Programme : ");

            String level =
                    input.readNonEmptyString("Niveau (L1, L2, L3, M1, M2) : ");

            Student student = new Student(
                    id,
                    studentNumber,
                    lastName,
                    firstName,
                    email,
                    program,
                    level
            );

            boolean updated = studentService.updateStudent(student);

            if (updated) {
                System.out.println("Étudiant modifié avec succès !");
            } else {
                System.out.println("La modification n'a pas été effectuée.");
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void deleteStudent() {
        try {
            int id = input.readPositiveInt("ID de l'étudiant à supprimer : ");

            Optional<Student> student = studentService.getStudentById(id);

            if (student.isEmpty()) {
                System.out.println("Aucun étudiant trouvé avec cet ID.");
                input.pause();
                return;
            }

            displayStudent(student.get());

            String confirmation = input.readNonEmptyString(
                    "Confirmer la suppression ? (oui/non) : "
            );

            if (confirmation.equalsIgnoreCase("oui")) {
                boolean deleted = studentService.deleteStudent(id);

                if (deleted) {
                    System.out.println("Étudiant supprimé avec succès !");
                } else {
                    System.out.println("La suppression n'a pas été effectuée.");
                }
            } else {
                System.out.println("Suppression annulée.");
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void displayStudent(Student student) {
        System.out.println("\n-------------------------------------------");
        System.out.println("ID              : " + student.getId());
        System.out.println("Numéro étudiant : " + student.getStudentNumber());
        System.out.println("Nom             : " + student.getLastName());
        System.out.println("Prénom          : " + student.getFirstName());
        System.out.println("Email           : " + student.getEmail());
        System.out.println("Programme       : " + student.getProgram());
        System.out.println("Niveau          : " + student.getLevel());
        System.out.println("-------------------------------------------");
    }
}
