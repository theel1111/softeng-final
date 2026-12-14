package spreadsheet.content;

import spreadsheet.Coordinate;
import spreadsheet.formula.Expression;
import spreadsheet.formula.parser.ShuntingYardParser;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A formula stored in a cell, e.g. "=A1+B1".
 * It keeps the text the user typed (shown and saved to S2V) and the parsed tree used to compute its value.
 * Parsing happens here, so a formula with a syntax error never reaches a cell.
 */
public class FormulaContent extends Content {

    private static final ShuntingYardParser PARSER = new ShuntingYardParser();

    private final String expressionText;
    private final Expression expression;

    public FormulaContent(String expressionText) {
        this.expressionText = expressionText;
        this.expression = PARSER.parse(expressionText);
    }

    public String getExpression() {
        return expressionText;
    }

    public Expression getTree() {
        return expression;
    }

    /** The cells this formula reads (a range counts as all its cells). */
    public Set<Coordinate> references() {
        Set<Coordinate> refs = new LinkedHashSet<>();
        expression.collectReferences(refs);
        return Collections.unmodifiableSet(refs);
    }

    @Override
    public String getText() {
        return expressionText;
    }
}
