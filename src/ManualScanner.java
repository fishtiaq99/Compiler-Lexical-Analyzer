// Compiler Construction Assignment
// Fatima Ishtiaq 23i-0696
// Eshaal Malik 23i-0732
// Section E

import java.util.regex.*;
import java.util.*;
import java.nio.file.*;

public class ManualScanner {

    private String input;
    private int pos = 0;
    private int line = 1;
    private int col = 1;

    private List<Token> tokens = new ArrayList<>();
    private Map<TokenType, Integer> stats = new HashMap<>();

    private SymbolTable symbolTable = new SymbolTable();
    private ErrorHandler errorHandler = new ErrorHandler();

    private static class Rule {
        TokenType type;
        Pattern pattern;
        boolean skip;

        Rule(TokenType t, String regex, boolean skip) {
            this.type = t;
            this.pattern = Pattern.compile(regex);
            this.skip = skip;
        }
    }

    private List<Rule> rules = new ArrayList<>();

    public ManualScanner(String input) {
        this.input = input;
        initRules();
    }

    /* ------------------ RULE DEFINITIONS ------------------ */

    private void initRules() {

        // 1. Multi-line comments
        rules.add(new Rule(TokenType.COMMENT_MULTI,
                "#\\*([^*]|\\*+[^*#])*\\*+#", true));

        // 2. Single-line comments
        rules.add(new Rule(TokenType.COMMENT_SINGLE,
                "##[^\\n]*", true));

        // 3. Multi-character operators
        rules.add(new Rule(TokenType.ARITHMETIC_OPERATOR, "\\*\\*", false));
        rules.add(new Rule(TokenType.RELATIONAL_OPERATOR, "==|!=|<=|>=", false));
        rules.add(new Rule(TokenType.LOGICAL_OPERATOR, "&&|\\|\\|", false));
        rules.add(new Rule(TokenType.INCREMENT_DECREMENT, "\\+\\+|--", false));
        rules.add(new Rule(TokenType.ASSIGNMENT_OPERATOR, "\\+=|-=|\\*=|/=", false));

        // 4. Keywords
        rules.add(new Rule(TokenType.KEYWORD,
                "(start|finish|loop|condition|declare|output|input|function|return|break|continue|else)", false));

        // 5. Boolean
        rules.add(new Rule(TokenType.BOOLEAN_LITERAL,
                "(true|false)", false));

        // 6. Identifier
        rules.add(new Rule(TokenType.IDENTIFIER,
                "[A-Z][a-z0-9_]{0,30}", false));

        // 7. Float
        rules.add(new Rule(TokenType.FLOAT_LITERAL,
                "[+-]?[0-9]+\\.[0-9]{1,6}([eE][+-]?[0-9]+)?", false));

        // 8. Integer
        rules.add(new Rule(TokenType.INTEGER_LITERAL,
                "[+-]?[0-9]+", false));

        // 9. String
        rules.add(new Rule(TokenType.STRING_LITERAL,
                "\"([^\"\\\\\\n]|\\\\[\"\\\\ntr])*\"", false));

        // 10. Char
        rules.add(new Rule(TokenType.CHAR_LITERAL,
                "'([^'\\\\\\n]|\\\\['\\\\ntr])'", false));

        // 11. Single char operators
        rules.add(new Rule(TokenType.ARITHMETIC_OPERATOR, "[+\\-*/%]", false));
        rules.add(new Rule(TokenType.RELATIONAL_OPERATOR, "[<>]", false));
        rules.add(new Rule(TokenType.LOGICAL_OPERATOR, "!", false));
        rules.add(new Rule(TokenType.ASSIGNMENT_OPERATOR, "=", false));

        // 12. Punctuators
        rules.add(new Rule(TokenType.PUNCTUATOR,
                "[(){}\\[\\],;:]", false));

        // 13. Whitespace
        rules.add(new Rule(TokenType.WHITESPACE,
                "[ \\t\\r\\n]+", true));
    }

    /* ------------------ SCANNER CORE ------------------ */

    public void scan() {

        while (pos < input.length()) {

            MatchResult bestMatch = null;
            Rule bestRule = null;

            String remaining = input.substring(pos);

            for (Rule rule : rules) {
                Matcher m = rule.pattern.matcher(remaining);
                if (m.lookingAt()) {

                    if (bestMatch == null ||
                            m.end() > bestMatch.end()) {
                        bestMatch = m.toMatchResult();
                        bestRule = rule;
                    }
                }
            }

            if (bestMatch == null) {
                handleInvalidChar();
                continue;
            }

            String lexeme = bestMatch.group();

            if (!bestRule.skip) {
                addToken(bestRule.type, lexeme);
            } else {
                updateLineColumn(lexeme);
            }

            pos += lexeme.length();
        }
    }

    /* ------------------ TOKEN CREATION ------------------ */

    private void addToken(TokenType type, String lexeme) {

        Token token = new Token(type, lexeme, line, col);
        tokens.add(token);

        stats.put(type, stats.getOrDefault(type, 0) + 1);

        if (type == TokenType.IDENTIFIER) {
            symbolTable.add(lexeme, line);
        }

        updateLineColumn(lexeme);
    }

    /* ------------------ POSITION TRACKING ------------------ */

    private void updateLineColumn(String text) {
        for (char c : text.toCharArray()) {
            if (c == '\n') {
                line++;
                col = 1;
            } else {
                col++;
            }
        }
    }

    /* ------------------ ERROR HANDLING ------------------ */

    private void handleInvalidChar() {
        char c = input.charAt(pos);

        errorHandler.report(
                "Invalid Character",
                line,
                col,
                String.valueOf(c),
                "Character not recognized");

        pos++;
        col++;
    }

    /* ------------------ OUTPUT METHODS ------------------ */

    public void printTokens() {
        for (Token t : tokens)
            System.out.println(t);
    }

    public void printStatistics() {
        System.out.println("\n--- Statistics ---");
        int total = tokens.size();

        System.out.println("Total Tokens: " + total);
        System.out.println("Lines Processed: " + line);

        for (TokenType t : stats.keySet()) {
            System.out.println(t + ": " + stats.get(t));
        }
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    /* ------------------ MAIN FOR TESTING ------------------ */

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Usage: java ManualScanner <file>");
            return;
        }

        String code = Files.readString(Path.of(args[0]));

        ManualScanner scanner = new ManualScanner(code);
        scanner.scan();

        scanner.printTokens();
        scanner.printStatistics();

        System.out.println("\n--- Symbol Table ---");
        scanner.getSymbolTable().print();
    }
}
