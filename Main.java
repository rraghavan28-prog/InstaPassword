import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.Console;
import java.util.Arrays;
import java.util.Scanner;

public class Main {

    static int score = 0;
    static final int REQUIRED_SCORE = 7;
    static final int CLIPBOARD_SECONDS = 20;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Password input with IDE fallback
        Console console = System.console();
        char[] passwordChars;

        if (console != null) {
            passwordChars = console.readPassword("Type password without looking: ");
        } else {
            System.out.println("IDE detected — password WILL be visible.");
            passwordChars = scanner.nextLine().toCharArray();
        }
        String password = new String(passwordChars);

        // Judge Bot conversation
        System.out.println("\nWhy do you want to check Instagram right now?");
        String reason = scanner.nextLine().toLowerCase();
        evaluateReason(reason);

        System.out.println("Is this time-sensitive? (yes/no)");
        if (scanner.nextLine().equalsIgnoreCase("yes")) score += 3;

        System.out.println("Is someone waiting on you? (yes/no)");
        if (scanner.nextLine().equalsIgnoreCase("yes")) score += 3;

        System.out.println("Is this related to safety, planning, or coordination? (yes/no)");
        if (scanner.nextLine().equalsIgnoreCase("yes")) score += 4;

        // Decision
        if (score >= REQUIRED_SCORE) {
            unlock(password);
        } else {
            System.out.println("\nAccess denied. Wait until your normal unlock time.");
        }

        // Cleanup
        Arrays.fill(passwordChars, '\0'); // wipe char[]
        scanner.close();
    }

    // Heuristic scoring method
    static void evaluateReason(String reason) {
        if (reason.contains("waiting") || reason.contains("message")) score += 2;
        if (reason.contains("emergency")) score += 4;
        if (reason.contains("bored") || reason.contains("scroll")) score -= 4;
    }

    // Clipboard unlock with 20-second timeout
    static void unlock(String password) {
        System.out.println("\nApproved. Password copied to clipboard for " + CLIPBOARD_SECONDS + " seconds.");

        StringSelection selection = new StringSelection(password);
        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(selection, null);

        try {
            Thread.sleep(CLIPBOARD_SECONDS * 1000L);
        } catch (InterruptedException ignored) {}

        // Clear clipboard after timeout
        Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new StringSelection(""), null);
    }
}
