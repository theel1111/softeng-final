package spreadsheet.formula.parser;

import spreadsheet.Coordinate;
import spreadsheet.formula.Argument;
import spreadsheet.formula.CellValues;
import spreadsheet.formula.Expression;

import java.util.List;
import java.util.Set;

/** Lets a calculation such as A1*2 be used as one function argument: SUMA(A1*2;3). */
class ExpressionArgument implements Argument {

    private final Expression expression;

    ExpressionArgument(Expression expression) {
        this.expression = expression;
    }

    @Override
    public void collectValues(CellValues values, List<Double> out) {
        out.add(expression.evaluate(values));
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        expression.collectReferences(refs);
    }
}
