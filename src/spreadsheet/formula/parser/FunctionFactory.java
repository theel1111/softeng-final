package spreadsheet.formula.parser;

import spreadsheet.FormulaSyntaxException;
import spreadsheet.formula.Argument;
import spreadsheet.formula.functions.Max;
import spreadsheet.formula.functions.Min;
import spreadsheet.formula.functions.Promedio;
import spreadsheet.formula.functions.Suma;
import spreadsheet.formula.operands.Function;

import java.util.List;

/** Creates the function object for a name (Factory pattern). Adding a function = one more case here. */
public final class FunctionFactory {

    private FunctionFactory() {
    }

    public static Function create(String name, List<Argument> arguments) {
        if (arguments.isEmpty()) {
            throw new FormulaSyntaxException(name + " needs at least one argument");
        }
        switch (name) {
            case "SUMA": return new Suma(arguments);
            case "MIN": return new Min(arguments);
            case "MAX": return new Max(arguments);
            case "PROMEDIO": return new Promedio(arguments);
            default: throw new FormulaSyntaxException("unknown function '" + name + "'");
        }
    }
}
