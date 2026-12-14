package spreadsheet;

/** Base class for every error the spreadsheet reports to the user. */
public class SpreadsheetException extends RuntimeException {
    public SpreadsheetException(String message) {
        super(message);
    }
}
