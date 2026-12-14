package spreadsheet.formula;

import org.junit.jupiter.api.Test;
import spreadsheet.ContentException;
import spreadsheet.Spreadsheet;
import spreadsheet.formula.operands.NumericValue;

import static org.junit.jupiter.api.Assertions.*;

/** Step 4: formula trees built by hand (no parser), evaluated on an empty sheet. */
class ExpressionTest {

    private final Spreadsheet sheet = new Spreadsheet();

    private static Expression num(double n) {
        return new NumericValue(n);
    }

    private static Expression op(char symbol, Expression left, Expression right) {
        return new BinaryOperation(new Operator(symbol), left, right);
    }

    @Test
    void onePlusTwo() {
        assertEquals(3, op('+', num(1), num(2)).evaluate(sheet));
    }

    @Test
    void threeTimesFivePlusFour() {
        // 3*5+4 as a tree: + ( * (3, 5), 4 )
        assertEquals(19, op('+', op('*', num(3), num(5)), num(4)).evaluate(sheet));
    }

    @Test
    void subtractionAndDivision() {
        assertEquals(2, op('/', op('-', num(10), num(4)), num(3)).evaluate(sheet));
    }

    @Test
    void negation() {
        assertEquals(-5, new Negation(num(5)).evaluate(sheet));
    }

    @Test
    void divisionByZeroIsAnError() {
        assertThrows(ContentException.class, () -> op('/', num(1), num(0)).evaluate(sheet));
    }

    @Test
    void operatorPrecedence() {
        assertEquals(2, new Operator('*').getPrecedence());
        assertEquals(1, new Operator('+').getPrecedence());
    }
}
