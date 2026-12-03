package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

import java.util.List;
import java.util.Optional;

public class LoanMenu {

    private final InputHelper input;
    private final LoanService loanService;

    public LoanMenu(InputHelper input, LoanService loanService) {
        this.input = input;
        this.loanService = loanService;
    }

    public void show() {
        int choice;

        do {
            System.out.println("\n========== GESTION DES EMPRUNTS ==========");
            System.out.println("1. Enregistrer un emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Rechercher un emprunt par ID");
            System.out.println("4. Afficher les emprunts d'un étudiant");
            System.out.println("5. Afficher les emprunts actifs d'un étudiant");
            System.out.println("6. Afficher les emprunts en retard");
            System.out.println("7. Afficher tous les emprunts actifs");
            System.out.println("0. Retour");
            System.out.println("==========================================");

            choice = input.readInt("Votre choix : ");

            switch (choice) {
                case 1 -> borrowBook();
                case 2 -> returnBook();
                case 3 -> findById();
                case 4 -> findByStudent();
                case 5 -> findActiveLoansByStudent();
                case 6 -> findOverdueLoans();
                case 7 -> findAllActiveLoans();
                case 0 -> System.out.println("Retour au menu principal...");
                default -> System.out.println("Choix invalide.");
            }

        } while (choice != 0);
    }

    /**
     * Enregistre un nouvel emprunt.
     */
    private void borrowBook() {
        try {
            System.out.println("\n--- Enregistrer un emprunt ---");

            int studentId =
                    input.readPositiveInt("ID de l'étudiant : ");

            int bookId =
                    input.readPositiveInt("ID du livre : ");

            loanService.borrowBook(studentId, bookId);

            System.out.println("Emprunt enregistré avec succès !");

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Enregistre le retour d'un livre.
     */
    private void returnBook() {
        try {
            System.out.println("\n--- Enregistrer un retour ---");

            int loanId =
                    input.readPositiveInt("ID de l'emprunt : ");

            loanService.returnBook(loanId);

            System.out.println("Retour enregistré avec succès !");

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Recherche un emprunt par son identifiant.
     */
    private void findById() {
        try {
            int id = input.readPositiveInt("ID de l'emprunt : ");

            Optional<Loan> loan = loanService.getLoanById(id);

            if (loan.isPresent()) {
                displayLoan(loan.get());
            } else {
                System.out.println("Aucun emprunt trouvé avec cet ID.");
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Affiche tous les emprunts d'un étudiant.
     */
    private void findByStudent() {
        try {
            int studentId =
                    input.readPositiveInt("ID de l'étudiant : ");

            List<Loan> loans =
                    loanService.getLoansByStudent(studentId);

            displayLoans(loans);

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Affiche les emprunts actifs d'un étudiant.
     */
    private void findActiveLoansByStudent() {
        try {
            int studentId =
                    input.readPositiveInt("ID de l'étudiant : ");

            List<Loan> loans =
                    loanService.getActiveLoansByStudent(studentId);

            displayLoans(loans);

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Affiche tous les emprunts en retard.
     */
    private void findOverdueLoans() {
        try {
            List<Loan> loans = loanService.getOverdueLoans();

            System.out.println("\n--- Emprunts en retard ---");

            displayLoans(loans);

        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Affiche tous les emprunts non encore retournés.
     */
    private void findAllActiveLoans() {
        try {
            List<Loan> loans = loanService.getAllActiveLoans();

            System.out.println("\n--- Tous les emprunts actifs ---");

            displayLoans(loans);

        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    /**
     * Affiche une liste d'emprunts.
     */
    private void displayLoans(List<Loan> loans) {

        if (loans.isEmpty()) {
            System.out.println("Aucun emprunt trouvé.");
            return;
        }

        for (Loan loan : loans) {
            displayLoan(loan);
        }
    }

    /**
     * Affiche les informations d'un emprunt.
     */
    private void displayLoan(Loan loan) {

        System.out.println("\n-------------------------------------------");
        System.out.println("ID emprunt       : " + loan.getId());
        System.out.println("ID étudiant      : " + loan.getStudentId());
        System.out.println("ID livre         : " + loan.getBookId());
        System.out.println("Date emprunt     : " + loan.getLoanDate());
        System.out.println("Date échéance    : " + loan.getDueDate());

        System.out.println("Date de retour   : "
                + (loan.getReturnDate() == null
                ? "Non retourné"
                : loan.getReturnDate()));

        System.out.println("Pénalité         : "
                + loan.getPenalty() + " FCFA");

        System.out.println("-------------------------------------------");
    }
}
