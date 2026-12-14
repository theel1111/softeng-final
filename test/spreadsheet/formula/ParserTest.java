package spreadsheet.formula;

import org.junit.jupiter.api.Test;
import spreadsheet.FormulaSyntaxException;
import spreadsheet.Spreadsheet;
import spreadsheet.formula.parser.ShuntingYardParser;

import static org.junit.jupiter.api.Assertions.*;

/** Step 10: our own Shunting Yard parser. */
class ParserTest {

    private final ShuntingYardParser parser = new ShuntingYardParser();
    private final Spreadsheet sheet = new Spreadsheet();

    private double eval(String formula) {
        return parser.parse(formula).evaluate(sheet);
    }

    @Test
    void precedenceAndParentheses() {
        assertEquals(3, eval("=1+2"));
        assertEquals(19, eval("=3*5+4"));
        assertEquals(7, eval("=1+2*3"));
        assertEquals(9, eval("=(1+2)*3"));
        assertEquals(1, eval("=8/4/2"));   // left-associative
        assertEquals(4, eval("=10-4-2"));  // left-associative
    }

    @Test
    void decimalsAndSpaces() {
        assertEquals(3.5, eval("= 1.5 + 2"));
    }

    @Test
    void unaryMinus() {
        assertEquals(-3, eval("=-3"));
        assertEquals(-6, eval("=2*-3"));
        assertEquals(-2, eval("=-(1+1)"));
        assertEquals(5, eval("=+5"));
    }

    @Test
    void functions() {
        assertEquals(6, eval("=SUMA(1;2;3)"));
        assertEquals(1, eval("=MIN(3;1;2)"));
        assertEquals(3, eval("=MAX(3;1;2)"));
        assertEquals(2, eval("=PROMEDIO(1;2;3)"));
        assertEquals(6, eval("=suma(1,2,3)"));          // lowercase name, ',' as in S2V files
        assertEquals(5, eval("=SUMA(1;MAX(2;4))"));     // nested function
        assertEquals(10, eval("=SUMA(2*3;4)"));          // a calculation as an argument
        assertEquals(12, eval("=2*SUMA(1;5)"));
    }

    @Test
    void syntaxErrors() {
        for (String bad : new String[]{"=", "=1+", "=+*2", "=(1+2", "=1+2)", "=1 2", "=SUMA()", "=SUMA(1;)",
                "=FOO(1)", "=SUMA 1", "=A1:B2", "=A1:B2+1", "=1;2", "=1..2", "=A0", "=#", "=2(3)"}) {
            assertThrows(FormulaSyntaxException.class, () -> parser.parse(bad), bad);
        }
    }
}
