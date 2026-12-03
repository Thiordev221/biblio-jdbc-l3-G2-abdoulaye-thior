package sn.isi.biblio.ui;

import sn.isi.biblio.service.*;

public class MainMenu {

    private final InputHelper input;

    private final BookService bookService;
    private final AuthorService authorService;
    private final CategoryService categoryService;
    private final StudentService studentService;
    private final LoanService loanService;
    private final StatsService statsService;

    private final BookMenu bookMenu;
    private final AuthorMenu authorMenu;
    private final CategoryMenu categoryMenu;
    private final StudentMenu studentMenu;
    private final LoanMenu loanMenu;
    private final StatisticsMenu statisticsMenu;


    public MainMenu(
            InputHelper input,
            BookService bookService,
            AuthorService authorService,
            CategoryService categoryService,
            StudentService studentService,
            LoanService loanService,
            StatsService statsService
    ) {
        this.input = input;
        this.bookService = bookService;
        this.authorService = authorService;
        this.categoryService = categoryService;
        this.studentService = studentService;
        this.loanService = loanService;
        this.statsService = statsService;

        this.bookMenu = new BookMenu(input, bookService);
        this.authorMenu = new AuthorMenu(input, authorService);
        this.categoryMenu = new CategoryMenu(input, categoryService);
        this.studentMenu = new StudentMenu(input, studentService);
        this.loanMenu = new LoanMenu(input, loanService);
        this.statisticsMenu = new StatisticsMenu(input, statsService);
    }

    public void show() {

        int choice;

        do {
            displayMenu();

            choice = input.readInt("Votre choix : ");

            switch (choice) {

                case 1 -> bookMenu.show();

                case 2 -> authorMenu.show();

                case 3 -> categoryMenu.show();

                case 4 -> studentMenu.show();

                case 5 -> loanMenu.show();

                case 6 -> statisticsMenu.show();

                case 0 -> System.out.println(
                        "Merci d'avoir utilisé notre application !"
                );

                default -> System.out.println(
                        "Choix invalide. Veuillez réessayer."
                );
            }

            if (choice != 0) {
                input.pause();
            }

        } while (choice != 0);
    }

    private void displayMenu() {

        System.out.println("\n========================================");
        System.out.println("       GESTION DE BIBLIOTHÈQUE");
        System.out.println("========================================");

        System.out.println("1. Gestion des livres");
        System.out.println("2. Gestion des auteurs");
        System.out.println("3. Gestion des catégories");
        System.out.println("4. Gestion des étudiants");
        System.out.println("5. Gestion des emprunts");
        System.out.println("6. Statistiques");

        System.out.println("\n0. Quitter");

        System.out.println("========================================");
    }
}
