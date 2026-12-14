package spreadsheet.formula.parser;

/** One piece of a formula's text: a number, a cell, a range, a function name, an operator or punctuation. */
public class Token {

    public enum Type { NUMBER, CELL, RANGE, FUNCTION, OPERATOR, LEFT_PAREN, RIGHT_PAREN, SEPARATOR }

    private final Type type;
    private final String text;

    public Token(Type type, String text) {
        this.type = type;
        this.text = text;
    }

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return type + "(" + text + ")";
    }
}
