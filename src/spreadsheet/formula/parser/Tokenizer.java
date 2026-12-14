package spreadsheet.formula.parser;

import spreadsheet.FormulaSyntaxException;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a formula (without its leading '=') into tokens.
 * Examples: "SUMA(A1:B2;3)" -> FUNCTION(SUMA) ( RANGE(A1:B2) ; NUMBER(3) ).
 * Both ';' and ',' separate function arguments (',' is how S2V files store ';').
 */
public class Tokenizer {

    public List<Token> tokenize(String text) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < text.length() && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '.')) i++;
                String number = text.substring(start, i);
                if (number.chars().filter(ch -> ch == '.').count() > 1 || number.equals(".")) {
                    throw new FormulaSyntaxException("invalid number '" + number + "'");
                }
                tokens.add(new Token(Token.Type.NUMBER, number));
            } else if (Character.isLetter(c)) {
                int start = i;
                while (i < text.length() && Character.isLetter(text.charAt(i))) i++;
                int lettersEnd = i;
                while (i < text.length() && Character.isDigit(text.charAt(i))) i++;
                if (i > lettersEnd) {
                    String cell = text.substring(start, i).toUpperCase();
                    int afterSpaces = skipSpaces(text, i);
                    if (afterSpaces < text.length() && text.charAt(afterSpaces) == ':') {
                        int j = skipSpaces(text, afterSpaces + 1);
                        int s2 = j;
                        while (j < text.length() && Character.isLetter(text.charAt(j))) j++;
                        int l2 = j;
                        while (j < text.length() && Character.isDigit(text.charAt(j))) j++;
                        if (l2 == s2 || j == l2) {
                            throw new FormulaSyntaxException("a range needs two cells, e.g. A1:B3");
                        }
                        tokens.add(new Token(Token.Type.RANGE, cell + ":" + text.substring(s2, j).toUpperCase()));
                        i = j;
                    } else {
                        tokens.add(new Token(Token.Type.CELL, cell));
                    }
                } else {
                    tokens.add(new Token(Token.Type.FUNCTION, text.substring(start, i).toUpperCase()));
                }
            } else if ("+-*/".indexOf(c) >= 0) {
                tokens.add(new Token(Token.Type.OPERATOR, String.valueOf(c)));
                i++;
            } else if (c == '(') {
                tokens.add(new Token(Token.Type.LEFT_PAREN, "("));
                i++;
            } else if (c == ')') {
                tokens.add(new Token(Token.Type.RIGHT_PAREN, ")"));
                i++;
            } else if (c == ';' || c == ',') {
                tokens.add(new Token(Token.Type.SEPARATOR, ";"));
                i++;
            } else {
                throw new FormulaSyntaxException("unexpected character '" + c + "'");
            }
        }
        return tokens;
    }

    private static int skipSpaces(String text, int i) {
        while (i < text.length() && Character.isWhitespace(text.charAt(i))) i++;
        return i;
    }
}
