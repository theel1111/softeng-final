package spreadsheet.formula.functions;

import spreadsheet.formula.Argument;
import spreadsheet.formula.operands.Function;

import java.util.List;

/** MIN(...): the minimum of the values of its arguments. */
public class Min extends Function {

    public Min(List<Argument> arguments) {
        super(arguments);
    }

    @Override
    protected double compute(List<Double> numbers) {
        return numbers.stream().mapToDouble(Double::doubleValue).min().getAsDouble();
    }
}
