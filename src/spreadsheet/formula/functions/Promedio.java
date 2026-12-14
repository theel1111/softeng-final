package spreadsheet.formula.functions;

import spreadsheet.formula.Argument;
import spreadsheet.formula.operands.Function;

import java.util.List;

/** PROMEDIO(...): the arithmetic mean of the values of its arguments. */
public class Promedio extends Function {

    public Promedio(List<Argument> arguments) {
        super(arguments);
    }

    @Override
    protected double compute(List<Double> numbers) {
        double sum = 0; for (double n : numbers) sum += n; return sum / numbers.size();
    }
}
