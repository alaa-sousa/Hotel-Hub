package ui;

import java.util.Scanner;

/** Small helper to read input from the console. */
public final class MenuInput {

    private MenuInput() { }

    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "0";            // input closed -> behave like "exit"
        }
        return scanner.nextLine().trim();
    }
}
