package spreadsheet;

/** Setting a formula would make a cell depend on itself, directly or through other cells. */
public class CircularDependencyException extends SpreadsheetException {
    public CircularDependencyException(Coordinate cell) {
        super("Circular dependency: " + cell + " would depend on itself");
    }
}
