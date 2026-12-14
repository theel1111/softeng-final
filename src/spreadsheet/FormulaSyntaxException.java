package spreadsheet;

/** A formula the user typed cannot be parsed, e.g. "=1++" or "=SUMA(A1". */
public class FormulaSyntaxException extends SpreadsheetException {
    public FormulaSyntaxException(String message) {
        super("Syntax error: " + message);
    }
}
