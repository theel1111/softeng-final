package spreadsheet.formula;

import spreadsheet.ContentException;

/** One of + - * / between two operands. */
public class Operator {

    private final char symbol;

    public Operator(char symbol) {
        if ("+-*/".indexOf(symbol) < 0) {
            throw new IllegalArgumentException("Unknown operator: " + symbol);
        }
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    /** * and / bind tighter than + and -. */
    public int getPrecedence() {
        return symbol == '*' || symbol == '/' ? 2 : 1;
    }

    public double apply(double left, double right) {
        switch (symbol) {
            case '+': return left + right;
            case '-': return left - right;
            case '*': return left * right;
            default:
                if (right == 0) throw new ContentException("Division by zero");
                return left / right;
        }
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}
