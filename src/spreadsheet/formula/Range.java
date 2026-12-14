package spreadsheet.formula;

import spreadsheet.Coordinate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** A rectangle of cells inside a function, e.g. A1:B3. Only valid as a function argument. */
public class Range implements Argument {

    private final Coordinate topLeft;
    private final Coordinate bottomRight;

    public Range(Coordinate topLeft, Coordinate bottomRight) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
    }

    public Coordinate getTopLeft() {
        return topLeft;
    }

    public Coordinate getBottomRight() {
        return bottomRight;
    }

    /** Every cell in the rectangle, column by column (A1:B3 = A1, A2, A3, B1, B2, B3). Corners may be given in any order. */
    public List<Coordinate> cells() {
        int c1 = Math.min(topLeft.getColumnIndex(), bottomRight.getColumnIndex());
        int c2 = Math.max(topLeft.getColumnIndex(), bottomRight.getColumnIndex());
        int r1 = Math.min(topLeft.getRow(), bottomRight.getRow());
        int r2 = Math.max(topLeft.getRow(), bottomRight.getRow());
        List<Coordinate> result = new ArrayList<>();
        for (int c = c1; c <= c2; c++) {
            for (int r = r1; r <= r2; r++) {
                result.add(Coordinate.of(c, r));
            }
        }
        return result;
    }

    /** Empty cells in a range are skipped, as in common spreadsheets (they don't count in PROMEDIO). */
    @Override
    public void collectValues(CellValues values, List<Double> out) {
        for (Coordinate c : cells()) {
            if (!values.isEmpty(c)) {
                out.add(values.numberAt(c));
            }
        }
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        refs.addAll(cells());
    }

    @Override
    public String toString() {
        return topLeft + ":" + bottomRight;
    }
}
