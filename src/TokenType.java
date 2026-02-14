public enum TokenType {

    // keywords & identifiers
    KEYWORD,
    IDENTIFIER,

    // literals
    INTEGER_LITERAL,
    FLOAT_LITERAL,
    STRING_LITERAL,
    CHAR_LITERAL,
    BOOLEAN_LITERAL,

    // operators
    ARITHMETIC_OPERATOR,
    RELATIONAL_OPERATOR,
    LOGICAL_OPERATOR,
    ASSIGNMENT_OPERATOR,
    INCREMENT_DECREMENT,

    // symbols
    PUNCTUATOR,

    // comments
    COMMENT_SINGLE,
    COMMENT_MULTI,

    // whitespace
    WHITESPACE,

    // errors
    ERROR
}
