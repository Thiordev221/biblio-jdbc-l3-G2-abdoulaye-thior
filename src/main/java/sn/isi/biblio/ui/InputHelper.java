package sn.isi.biblio.ui;

import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public String readNonEmptyString(String message) {
        String value;

        do {
            value = readString(message);

            if (value.isBlank()) {
                System.out.println("Cette valeur est obligatoire.");
            }

        } while (value.isBlank());

        return value;
    }

    public int readInt(String message) {
        while (true) {
            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier valide.");
            }
        }
    }

    public int readPositiveInt(String message) {
        int value;

        do {
            value = readInt(message);

            if (value <= 0) {
                System.out.println("Veuillez saisir un nombre strictement positif.");
            }

        } while (value <= 0);

        return value;
    }

    public void pause() {
        System.out.println("\nAppuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }

    public Integer readOptionalInt(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            if (value.isEmpty()) {
                return null;
            }

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un entier valide.");
            }
        }
    }
}
