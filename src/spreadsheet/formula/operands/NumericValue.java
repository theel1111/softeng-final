package spreadsheet.formula.operands;

import spreadsheet.Coordinate;
import spreadsheet.formula.Argument;
import spreadsheet.formula.CellValues;
import spreadsheet.formula.Operand;

import java.util.List;
import java.util.Set;

/** A number typed inside a formula, e.g. the 27 in =SUMA(A1;27). */
public class NumericValue implements Operand, Argument {

    private final double num;

    public NumericValue(double num) {
        this.num = num;
    }

    public double getNum() {
        return num;
    }

    @Override
    public double evaluate(CellValues values) {
        return num;
    }

    @Override
    public void collectValues(CellValues values, List<Double> out) {
        out.add(num);
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        // a constant reads no cells
    }
}
