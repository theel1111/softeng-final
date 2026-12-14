package spreadsheet.formula;

import spreadsheet.Coordinate;

import java.util.Set;

/** An operator with its two operands, e.g. the "A1 + 2" part of a formula. */
public class BinaryOperation implements Expression {

    private final Operator operator;
    private final Expression left;
    private final Expression right;

    public BinaryOperation(Operator operator, Expression left, Expression right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override
    public double evaluate(CellValues values) {
        return operator.apply(left.evaluate(values), right.evaluate(values));
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        left.collectReferences(refs);
        right.collectReferences(refs);
    }

    public Operator getOperator() {
        return operator;
    }

    public Expression getLeft() {
        return left;
    }

    public Expression getRight() {
        return right;
    }
}
