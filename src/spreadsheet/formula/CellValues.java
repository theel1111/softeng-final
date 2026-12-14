package spreadsheet.formula;

import spreadsheet.Coordinate;

/** What a formula needs from the spreadsheet while it is evaluated: the numeric value of a cell. */
public interface CellValues {

    /** The numeric value of a cell. An empty cell counts as 0. */
    double numberAt(Coordinate coordinate);

    boolean isEmpty(Coordinate coordinate);
}
