package spreadsheet.formula;

import spreadsheet.Coordinate;

import java.util.Set;

/** A leading minus sign, e.g. the "-" in "=-A1" or "=2*-3". */
public class Negation implements Expression {

    private final Expression operand;

    public Negation(Expression operand) {
        this.operand = operand;
    }

    @Override
    public double evaluate(CellValues values) {
        return -operand.evaluate(values);
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        operand.collectReferences(refs);
    }
}
