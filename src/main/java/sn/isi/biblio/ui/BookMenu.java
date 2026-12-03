package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.service.BookService;

import java.util.List;
import java.util.Optional;

public class BookMenu {

    private final InputHelper input;
    private final BookService bookService;

    public BookMenu(InputHelper input, BookService bookService) {
        this.input = input;
        this.bookService = bookService;
    }

    public void show() {

        int choice;

        do {
            displayMenu();

            choice = input.readInt("Votre choix : ");

            try {
                switch (choice) {

                    case 1 -> addBook();

                    case 2 -> findBookById();

                    case 3 -> findBookByIsbn();

                    case 4 -> findBooksByTitle();

                    case 5 -> displayAllBooks();

                    case 6 -> updateBook();

                    case 7 -> deleteBook();

                    case 0 -> System.out.println(
                            "Retour au menu principal."
                    );

                    default -> System.out.println(
                            "Choix invalide."
                    );
                }

            } catch (BusinessRuleException | DaoException e) {
                System.out.println("\nErreur : " + e.getMessage());
            }

            if (choice != 0) {
                input.pause();
            }

        } while (choice != 0);
    }

    private void displayMenu() {

        System.out.println("\n========================================");
        System.out.println("             GESTION DES LIVRES");
        System.out.println("========================================");

        System.out.println("1. Ajouter un livre");
        System.out.println("2. Rechercher un livre par ID");
        System.out.println("3. Rechercher un livre par ISBN");
        System.out.println("4. Rechercher des livres par titre");
        System.out.println("5. Afficher tous les livres");
        System.out.println("6. Modifier un livre");
        System.out.println("7. Supprimer un livre");

        System.out.println("\n0. Retour au menu principal");

        System.out.println("========================================");
    }

    private void addBook() {

        System.out.println("\n--- AJOUT D'UN LIVRE ---");

        String isbn = input.readNonEmptyString("ISBN : ");
        String title = input.readNonEmptyString("Titre : ");

        Integer publicationYear = input.readOptionalInt(
                "Année de publication (laisser vide si inconnue) : "
        );

        String publisher = input.readString("Éditeur : ");

        int pageCount = input.readPositiveInt("Nombre de pages : ");

        int totalCopies = input.readInt("Nombre total d'exemplaires : ");

        int availableCopies = input.readInt(
                "Nombre d'exemplaires disponibles : "
        );

        int categoryId = input.readPositiveInt("ID de la catégorie : ");

        int authorId = input.readPositiveInt("ID de l'auteur : ");

        Book book = new Book(
                isbn,
                title,
                publicationYear,
                publisher,
                pageCount,
                totalCopies,
                availableCopies,
                categoryId,
                authorId
        );

        Book createdBook = bookService.createBook(book);

        System.out.println("\nLivre ajouté avec succès !");
        System.out.println(createdBook);
    }

    private void findBookById() {

        System.out.println("\n--- RECHERCHE PAR ID ---");

        int id = input.readPositiveInt("ID du livre : ");

        Optional<Book> result = bookService.getBookById(id);

        if (result.isPresent()) {
            displayBook(result.get());
        } else {
            System.out.println("Aucun livre trouvé avec cet ID.");
        }
    }

    private void findBookByIsbn() {

        System.out.println("\n--- RECHERCHE PAR ISBN ---");

        String isbn = input.readNonEmptyString("ISBN : ");

        Optional<Book> result = bookService.getBookByIsbn(isbn);

        if (result.isPresent()) {
            displayBook(result.get());
        } else {
            System.out.println("Aucun livre trouvé avec cet ISBN.");
        }
    }

    private void findBooksByTitle() {

        System.out.println("\n--- RECHERCHE PAR TITRE ---");

        String keyword = input.readNonEmptyString(
                "Mot-clé du titre : "
        );

        List<Book> books = bookService.getBooksByTitle(keyword);

        displayBooks(books);
    }

    private void displayAllBooks() {

        System.out.println("\n--- LISTE DES LIVRES ---");

        List<Book> books = bookService.getAllBooks();

        displayBooks(books);
    }

    private void updateBook() {

        System.out.println("\n--- MODIFICATION D'UN LIVRE ---");

        int id = input.readPositiveInt("ID du livre à modifier : ");

        Optional<Book> result = bookService.getBookById(id);

        if (result.isEmpty()) {
            System.out.println("Livre introuvable.");
            return;
        }

        Book existingBook = result.get();

        System.out.println("\nLivre actuel :");
        displayBook(existingBook);

        System.out.println("\nSaisissez les nouvelles informations.");

        String isbn = input.readNonEmptyString(
                "ISBN : "
        );

        String title = input.readNonEmptyString(
                "Titre : "
        );

        Integer publicationYear = input.readOptionalInt(
                "Année de publication : "
        );

        String publisher = input.readString("Éditeur : ");

        int pageCount = input.readPositiveInt(
                "Nombre de pages : "
        );

        int totalCopies = input.readInt(
                "Nombre total d'exemplaires : "
        );

        int categoryId = input.readPositiveInt(
                "ID de la catégorie : "
        );

        int authorId = input.readPositiveInt(
                "ID de l'auteur : "
        );

        Book book = new Book(
                id,
                isbn,
                title,
                publicationYear,
                publisher,
                pageCount,
                totalCopies,
                existingBook.getAvailableCopies(),
                categoryId,
                authorId
        );

        boolean updated = bookService.updateBook(book);

        if (updated) {
            System.out.println("\nLivre modifié avec succès !");
        } else {
            System.out.println("\nAucune modification effectuée.");
        }
    }

    private void deleteBook() {

        System.out.println("\n--- SUPPRESSION D'UN LIVRE ---");

        int id = input.readPositiveInt("ID du livre à supprimer : ");

        Optional<Book> result = bookService.getBookById(id);

        if (result.isEmpty()) {
            System.out.println("Livre introuvable.");
            return;
        }

        displayBook(result.get());

        String confirmation = input.readString(
                "\nConfirmer la suppression ? (O/N) : "
        );

        if (confirmation.equalsIgnoreCase("O")) {

            boolean deleted = bookService.deleteBook(id);

            if (deleted) {
                System.out.println("Livre supprimé avec succès.");
            } else {
                System.out.println("Suppression impossible.");
            }

        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private void displayBooks(List<Book> books) {

        if (books.isEmpty()) {
            System.out.println("Aucun livre trouvé.");
            return;
        }

        for (Book book : books) {
            displayBook(book);
        }
    }

    private void displayBook(Book book) {

        System.out.println("----------------------------------------");
        System.out.println("ID                 : " + book.getId());
        System.out.println("ISBN               : " + book.getIsbn());
        System.out.println("Titre              : " + book.getTitle());
        System.out.println("Année              : " + book.getPublicationYear());
        System.out.println("Éditeur            : " + book.getPublisher());
        System.out.println("Nombre de pages    : " + book.getPageCount());
        System.out.println("Exemplaires totaux : " + book.getTotalCopies());
        System.out.println("Exemplaires dispo. : " + book.getAvailableCopies());
        System.out.println("ID catégorie       : " + book.getCategoryId());
        System.out.println("ID auteur          : " + book.getAuthorId());
        System.out.println("----------------------------------------");
    }
}
