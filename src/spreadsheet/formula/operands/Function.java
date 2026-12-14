package spreadsheet.formula.operands;

import spreadsheet.ContentException;
import spreadsheet.Coordinate;
import spreadsheet.formula.Argument;
import spreadsheet.formula.CellValues;
import spreadsheet.formula.Operand;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A function such as SUMA(A1:B2;3). It has one or more arguments, and it is itself
 * both an Operand (usable in a formula) and an Argument (usable inside another function).
 * Each subclass only says how to combine the numbers (Template Method pattern).
 */
public abstract class Function implements Operand, Argument {

    private final List<Argument> arguments;

    protected Function(List<Argument> arguments) {
        if (arguments == null || arguments.isEmpty()) {
            throw new IllegalArgumentException(getClass().getSimpleName() + " needs at least one argument");
        }
        this.arguments = new ArrayList<>(arguments);
    }

    public List<Argument> getArguments() {
        return arguments;
    }

    /** Combines the numbers of all arguments; never called with an empty list. */
    protected abstract double compute(List<Double> numbers);

    @Override
    public double evaluate(CellValues values) {
        List<Double> numbers = new ArrayList<>();
        for (Argument a : arguments) {
            a.collectValues(values, numbers);
        }
        if (numbers.isEmpty()) {
            throw new ContentException(getClass().getSimpleName().toUpperCase() + " has no values (all its cells are empty)");
        }
        return compute(numbers);
    }

    @Override
    public void collectValues(CellValues values, List<Double> out) {
        out.add(evaluate(values));
    }

    @Override
    public void collectReferences(Set<Coordinate> refs) {
        for (Argument a : arguments) {
            a.collectReferences(refs);
        }
    }
}
