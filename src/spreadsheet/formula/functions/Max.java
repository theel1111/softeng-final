package spreadsheet.formula.functions;

import spreadsheet.formula.Argument;
import spreadsheet.formula.operands.Function;

import java.util.List;

/** MAX(...): the maximum of the values of its arguments. */
public class Max extends Function {

    public Max(List<Argument> arguments) {
        super(arguments);
    }

    @Override
    protected double compute(List<Double> numbers) {
        return numbers.stream().mapToDouble(Double::doubleValue).max().getAsDouble();
    }
}
