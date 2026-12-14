package spreadsheet.formula.operands;

import spreadsheet.Coordinate;
import spreadsheet.formula.Argument;
import spreadsheet.formula.CellValues;
import spreadsheet.formula.Operand;

import java.util.List;
import java.util.Set;

/** A cell named inside a formula, e.g. the A1 in =A1+B1. Holds only the address. */
public class CellReference implements Operand, Argument {

    private final Coordinate coordinate;

    public CellReference(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    /** In an expression, an empty cell counts as 0. */
    @Override
    public double evaluate(CellValues values) {
        return values.numberAt(coordinate);
    }

    /** As a function argument a single cell is a one-cell range, so an empty cell is skipped. */
    @Override
    public void collectValues(CellValues values, List<Double> out) {
        if (!values.isEmpty(coordinate)) {
            out.add(values.numberAt(coordinate));
        }
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        refs.add(coordinate);
    }
}
