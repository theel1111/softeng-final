package spreadsheet;

/** A value cannot be computed, e.g. a formula uses a text cell that is not a number, or divides by zero. */
public class ContentException extends SpreadsheetException {
    public ContentException(String message) {
        super(message);
    }
}
