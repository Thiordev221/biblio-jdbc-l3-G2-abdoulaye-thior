package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;

import java.util.List;
import java.util.Optional;

public class CategoryMenu {

    private final InputHelper input;
    private final CategoryService categoryService;

    public CategoryMenu(InputHelper input, CategoryService categoryService) {
        this.input = input;
        this.categoryService = categoryService;
    }

    public void show() {

        int choice;

        do {
            displayMenu();

            choice = input.readInt("Votre choix : ");

            try {
                switch (choice) {

                    case 1 -> addCategory();

                    case 2 -> findCategoryById();

                    case 3 -> findCategoryByLabel();

                    case 4 -> displayAllCategories();

                    case 5 -> updateCategory();

                    case 6 -> deleteCategory();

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
        System.out.println("           GESTION DES CATÉGORIES");
        System.out.println("========================================");

        System.out.println("1. Ajouter une catégorie");
        System.out.println("2. Rechercher une catégorie par ID");
        System.out.println("3. Rechercher une catégorie par libellé");
        System.out.println("4. Afficher toutes les catégories");
        System.out.println("5. Modifier une catégorie");
        System.out.println("6. Supprimer une catégorie");

        System.out.println("\n0. Retour au menu principal");

        System.out.println("========================================");
    }

    private void addCategory() {

        System.out.println("\n--- AJOUT D'UNE CATÉGORIE ---");

        String label = input.readNonEmptyString("Libellé : ");

        Category category = new Category(label);

        Category createdCategory =
                categoryService.createCategory(category);

        System.out.println("\nCatégorie ajoutée avec succès !");
        displayCategory(createdCategory);
    }

    private void findCategoryById() {

        System.out.println("\n--- RECHERCHE PAR ID ---");

        int id = input.readPositiveInt("ID de la catégorie : ");

        Optional<Category> result =
                categoryService.getCategoryById(id);

        if (result.isPresent()) {
            displayCategory(result.get());
        } else {
            System.out.println("Aucune catégorie trouvée avec cet ID.");
        }
    }

    private void findCategoryByLabel() {

        System.out.println("\n--- RECHERCHE PAR LIBELLÉ ---");

        String label = input.readNonEmptyString(
                "Libellé recherché : "
        );

        Optional<Category> result =
                categoryService.getCategoryByLabel(label);

        if (result.isPresent()) {
            displayCategory(result.get());
        } else {
            System.out.println("Aucune catégorie trouvée.");
        }
    }

    private void displayAllCategories() {

        System.out.println("\n--- LISTE DES CATÉGORIES ---");

        List<Category> categories =
                categoryService.getAllCategories();

        displayCategories(categories);
    }

    private void updateCategory() {

        System.out.println("\n--- MODIFICATION D'UNE CATÉGORIE ---");

        int id = input.readPositiveInt("ID de la catégorie : ");

        Optional<Category> result =
                categoryService.getCategoryById(id);

        if (result.isEmpty()) {
            System.out.println("Catégorie introuvable.");
            return;
        }

        System.out.println("\nInformations actuelles :");
        displayCategory(result.get());

        String label = input.readNonEmptyString(
                "Nouveau libellé : "
        );

        Category category = new Category(id, label);

        boolean updated = categoryService.updateCategory(category);

        if (updated) {
            System.out.println("\nCatégorie modifiée avec succès !");
        } else {
            System.out.println("\nAucune modification effectuée.");
        }
    }

    private void deleteCategory() {

        System.out.println("\n--- SUPPRESSION D'UNE CATÉGORIE ---");

        int id = input.readPositiveInt("ID de la catégorie : ");

        Optional<Category> result =
                categoryService.getCategoryById(id);

        if (result.isEmpty()) {
            System.out.println("Catégorie introuvable.");
            return;
        }

        displayCategory(result.get());

        String confirmation = input.readString(
                "\nConfirmer la suppression ? (O/N) : "
        );

        if (confirmation.equalsIgnoreCase("O")) {

            boolean deleted = categoryService.deleteCategory(id);

            if (deleted) {
                System.out.println("Catégorie supprimée avec succès.");
            } else {
                System.out.println("Suppression impossible.");
            }

        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private void displayCategories(List<Category> categories) {

        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie trouvée.");
            return;
        }

        for (Category category : categories) {
            displayCategory(category);
        }
    }

    private void displayCategory(Category category) {

        System.out.println("----------------------------------------");
        System.out.println("ID      : " + category.getId());
        System.out.println("Libellé : " + category.getLabel());
        System.out.println("----------------------------------------");
    }
}
