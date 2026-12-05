package sn.isi.biblio.ui;

import java.util.Scanner;

/** Lecture clavier avec contrôle de saisie. */
public class InputReader {

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    /** Texte obligatoire : redemande tant que la saisie est vide. */
    public String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("  Ce champ est obligatoire.");
        }
    }

    /** Texte facultatif : Entrée = garder la valeur actuelle (affichée entre crochets). */
    public String readWithDefault(String prompt, String current) {
        String value = readLine(prompt + " [" + (current == null ? "" : current) + "] : ");
        return value.isBlank() ? current : value;
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("  Veuillez saisir un nombre entier.");
            }
        }
    }

    /** Entier facultatif : Entrée = null. */
    public Integer readOptionalInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value.isBlank()) {
                return null;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("  Veuillez saisir un nombre entier (ou Entrée pour laisser vide).");
            }
        }
    }

    /** Entier avec valeur par défaut : Entrée = garder la valeur actuelle. */
    public Integer readIntWithDefault(String prompt, Integer current) {
        while (true) {
            String value = readLine(prompt + " [" + (current == null ? "" : current) + "] : ");
            if (value.isBlank()) {
                return current;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("  Veuillez saisir un nombre entier.");
            }
        }
    }

    public boolean confirm(String prompt) {
        String value = readLine(prompt + " (o/n) : ");
        return value.equalsIgnoreCase("o") || value.equalsIgnoreCase("oui");
    }
}
