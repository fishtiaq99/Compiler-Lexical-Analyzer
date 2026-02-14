import java.util.*;

public class ErrorHandler {

    private List<String> errors = new ArrayList<>();

    public void report(String type, int line, int col, String lexeme, String reason) {

        String msg = "Error [" + type + "] at (" +
                line + ":" + col + ") -> \"" +
                lexeme + "\" : " + reason;

        errors.add(msg);
        System.out.println(msg);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public void printAll() {

        if (errors.isEmpty()) {
            System.out.println("\nNo lexical errors found.");
            return;
        }

        System.out.println("\n--- Errors ---");
        for (String e : errors)
            System.out.println(e);
    }
}
