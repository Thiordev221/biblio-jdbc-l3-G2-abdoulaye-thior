package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.statistics.CategoryLoanCount;
import sn.isi.biblio.model.statistics.TopBorrowedBook;
import sn.isi.biblio.model.statistics.TopStudent;
import sn.isi.biblio.service.StatsService;

import java.util.List;

public class StatisticsMenu {

    private final InputHelper input;
    private final StatsService statsService;

    public StatisticsMenu(InputHelper input, StatsService statsService) {
        this.input = input;
        this.statsService = statsService;
    }

    public void show() {
        int choice;

        do {
            System.out.println("\n========== STATISTIQUES ==========");
            System.out.println("1. Livres les plus empruntés");
            System.out.println("2. Nombre d'emprunts par catégorie");
            System.out.println("3. Étudiants les plus actifs");
            System.out.println("4. Taux d'occupation de la bibliothèque");
            System.out.println("0. Retour");
            System.out.println("==================================");

            choice = input.readInt("Votre choix : ");

            switch (choice) {
                case 1 -> showTopBorrowedBooks();
                case 2 -> showLoansByCategory();
                case 3 -> showTopStudents();
                case 4 -> showOccupancyRate();
                case 0 -> System.out.println("Retour au menu principal...");
                default -> System.out.println("Choix invalide.");
            }

        } while (choice != 0);
    }

    private void showTopBorrowedBooks() {
        try {
            int limit = input.readPositiveInt(
                    "Nombre de livres à afficher : "
            );

            List<TopBorrowedBook> books =
                    statsService.getTopBorrowedBooks(limit);

            System.out.println("\n--- Livres les plus empruntés ---");

            if (books.isEmpty()) {
                System.out.println("Aucune donnée disponible.");
            } else {
                for (TopBorrowedBook book : books) {
                    System.out.println(
                            book.getLabel() + " | "
                                    + book.getTotal() + " emprunt(s)"
                    );
                }
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void showLoansByCategory() {
        try {
            List<CategoryLoanCount> categories =
                    statsService.getLoansByCategory();

            System.out.println("\n--- Emprunts par catégorie ---");

            if (categories.isEmpty()) {
                System.out.println("Aucune donnée disponible.");
            } else {
                for (CategoryLoanCount category : categories) {
                    System.out.println(
                            category.getLabel() + " | "
                                    + category.getTotal() + " emprunt(s)"
                    );
                }
            }

        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void showTopStudents() {
        try {
            int limit = input.readPositiveInt(
                    "Nombre d'étudiants à afficher : "
            );

            List<TopStudent> students =
                    statsService.getTopStudents(limit);

            System.out.println("\n--- Étudiants les plus actifs ---");

            if (students.isEmpty()) {
                System.out.println("Aucune donnée disponible.");
            } else {
                for (TopStudent student : students) {
                    System.out.println(
                            student.getLabel() + " | "
                                    + student.getTotal() + " emprunt(s)"
                    );
                }
            }

        } catch (BusinessRuleException | DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }

    private void showOccupancyRate() {
        try {
            double rate = statsService.getOccupancyRate();

            System.out.println("\n--- Taux d'occupation ---");
            System.out.printf("Taux d'occupation : %.2f %% %n", rate);

        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        input.pause();
    }
}
