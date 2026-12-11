package ui;

import java.util.Scanner;

public final class MenuInput {

    private MenuInput() { }

    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim();
    }
}
