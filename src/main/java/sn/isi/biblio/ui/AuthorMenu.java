package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.service.AuthorService;

import java.util.List;
import java.util.Optional;

public class AuthorMenu {

    private final InputHelper input;
    private final AuthorService authorService;

    public AuthorMenu(InputHelper input, AuthorService authorService) {
        this.input = input;
        this.authorService = authorService;
    }

    public void show() {

        int choice;

        do {
            displayMenu();

            choice = input.readInt("Votre choix : ");

            try {
                switch (choice) {

                    case 1 -> addAuthor();

                    case 2 -> findAuthorById();

                    case 3 -> findAuthorsByName();

                    case 4 -> findAuthorsByNationality();

                    case 5 -> displayAllAuthors();

                    case 6 -> updateAuthor();

                    case 7 -> deleteAuthor();

                    case 0 -> System.out.println(
                            "Retour au menu principal."
                    );

                    default -> System.out.println("Choix invalide.");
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
        System.out.println("             GESTION DES AUTEURS");
        System.out.println("========================================");

        System.out.println("1. Ajouter un auteur");
        System.out.println("2. Rechercher un auteur par ID");
        System.out.println("3. Rechercher des auteurs par nom");
        System.out.println("4. Rechercher des auteurs par nationalité");
        System.out.println("5. Afficher tous les auteurs");
        System.out.println("6. Modifier un auteur");
        System.out.println("7. Supprimer un auteur");

        System.out.println("\n0. Retour au menu principal");

        System.out.println("========================================");
    }

    private void addAuthor() {

        System.out.println("\n--- AJOUT D'UN AUTEUR ---");

        String lastName = input.readNonEmptyString("Nom : ");

        String firstName = input.readNonEmptyString("Prénom : ");

        String nationality = input.readString("Nationalité : ");

        Author author = new Author(
                lastName,
                firstName,
                nationality.isBlank() ? null : nationality
        );

        Author createdAuthor = authorService.createAuthor(author);

        System.out.println("\nAuteur ajouté avec succès !");
        displayAuthor(createdAuthor);
    }

    private void findAuthorById() {

        System.out.println("\n--- RECHERCHE PAR ID ---");

        int id = input.readPositiveInt("ID de l'auteur : ");

        Optional<Author> result = authorService.getAuthorById(id);

        if (result.isPresent()) {
            displayAuthor(result.get());
        } else {
            System.out.println("Aucun auteur trouvé avec cet ID.");
        }
    }

    private void findAuthorsByName() {

        System.out.println("\n--- RECHERCHE PAR NOM ---");

        String name = input.readNonEmptyString("Nom recherché : ");

        List<Author> authors = authorService.getAuthorsByName(name);

        displayAuthors(authors);
    }

    private void findAuthorsByNationality() {

        System.out.println("\n--- RECHERCHE PAR NATIONALITÉ ---");

        String nationality = input.readNonEmptyString(
                "Nationalité recherchée : "
        );

        List<Author> authors =
                authorService.getAuthorsByNationality(nationality);

        displayAuthors(authors);
    }

    private void displayAllAuthors() {

        System.out.println("\n--- LISTE DES AUTEURS ---");

        List<Author> authors = authorService.getAllAuthors();

        displayAuthors(authors);
    }

    private void updateAuthor() {

        System.out.println("\n--- MODIFICATION D'UN AUTEUR ---");

        int id = input.readPositiveInt("ID de l'auteur : ");

        Optional<Author> result = authorService.getAuthorById(id);

        if (result.isEmpty()) {
            System.out.println("Auteur introuvable.");
            return;
        }

        System.out.println("\nInformations actuelles :");
        displayAuthor(result.get());

        System.out.println("\nNouvelles informations :");

        String lastName = input.readNonEmptyString("Nom : ");

        String firstName = input.readNonEmptyString("Prénom : ");

        String nationality = input.readString("Nationalité : ");

        Author author = new Author(
                id,
                lastName,
                firstName,
                nationality.isBlank() ? null : nationality
        );

        boolean updated = authorService.updateAuthor(author);

        if (updated) {
            System.out.println("\nAuteur modifié avec succès !");
        } else {
            System.out.println("\nAucune modification effectuée.");
        }
    }

    private void deleteAuthor() {

        System.out.println("\n--- SUPPRESSION D'UN AUTEUR ---");

        int id = input.readPositiveInt("ID de l'auteur : ");

        Optional<Author> result = authorService.getAuthorById(id);

        if (result.isEmpty()) {
            System.out.println("Auteur introuvable.");
            return;
        }

        displayAuthor(result.get());

        String confirmation = input.readString(
                "\nConfirmer la suppression ? (O/N) : "
        );

        if (confirmation.equalsIgnoreCase("O")) {

            boolean deleted = authorService.deleteAuthor(id);

            if (deleted) {
                System.out.println("Auteur supprimé avec succès.");
            } else {
                System.out.println("Suppression impossible.");
            }

        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private void displayAuthors(List<Author> authors) {

        if (authors.isEmpty()) {
            System.out.println("Aucun auteur trouvé.");
            return;
        }

        for (Author author : authors) {
            displayAuthor(author);
        }
    }

    private void displayAuthor(Author author) {

        System.out.println("----------------------------------------");
        System.out.println("ID          : " + author.getId());
        System.out.println("Nom         : " + author.getLastName());
        System.out.println("Prénom      : " + author.getFirstName());
        System.out.println("Nationalité : " + author.getNationality());
        System.out.println("----------------------------------------");
    }
}
