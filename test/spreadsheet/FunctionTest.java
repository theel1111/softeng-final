package spreadsheet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Steps 8-9: SUMA, MIN, MAX, PROMEDIO with cells and ranges. */
class FunctionTest {

    @Test
    void functionsWithCells() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "4");
        sheet.setContent("A2", "8");
        sheet.setContent("B1", "=SUMA(A1;A2;3)");
        sheet.setContent("B2", "=MIN(A1;A2)");
        sheet.setContent("B3", "=MAX(A1;A2)");
        sheet.setContent("B4", "=PROMEDIO(A1;A2)");
        assertEquals(15, sheet.getNumber("B1"));
        assertEquals(4, sheet.getNumber("B2"));
        assertEquals(8, sheet.getNumber("B3"));
        assertEquals(6, sheet.getNumber("B4"));
    }

    /** The SUMA(A1:B2) example from the project statement: 1+2+3+4 = 10. */
    @Test
    void pdfRangeExample() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "1");
        sheet.setContent("B1", "2");
        sheet.setContent("A2", "3");
        sheet.setContent("B2", "4");
        sheet.setContent("A3", "=SUMA(A1:B2)");
        assertEquals(10, sheet.getNumber("A3"));
        sheet.setContent("B2", "40"); // a cell inside the range changes
        assertEquals(46, sheet.getNumber("A3"));
    }

    @Test
    void rangeCellsAreColumnByColumn() {
        spreadsheet.formula.Range r = new spreadsheet.formula.Range(Coordinate.parse("B2"), Coordinate.parse("E3"));
        assertEquals("[B2, B3, C2, C3, D2, D3, E2, E3]", r.cells().toString());
    }

    @Test
    void emptyCellsInARangeAreSkipped() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "2");
        sheet.setContent("A3", "4");
        sheet.setContent("B1", "=PROMEDIO(A1:A3)");
        assertEquals(3, sheet.getNumber("B1")); // (2+4)/2, A2 is empty
    }

    @Test
    void functionOverOnlyEmptyCellsIsAnError() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("B1", "=PROMEDIO(A1:A3)");
        assertEquals("#ERROR", sheet.getValueText("B1"));
    }

    /** The complex formula from the project statement. */
    @Test
    void pdfComplexFormula() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "2");
        sheet.setContent("A2", "1");
        sheet.setContent("B5", "3");   // SUMA's range A2:B5 -> 1 + 3
        sheet.setContent("B6", "4");
        sheet.setContent("D8", "2");
        sheet.setContent("C1", "5");
        sheet.setContent("D6", "10");  // also inside B6:D8 -> PROMEDIO = (4 + 10 + 2) / 3
        sheet.setContent("E1", "=1 + A1*((SUMA(A2:B5;PROMEDIO(B6:D8);C1;27)/4)+(D6-D8))");
        double promedio = (4 + 10 + 2) / 3.0;
        double suma = (1 + 3) + promedio + 5 + 27;
        assertEquals(1 + 2 * ((suma / 4) + (10 - 2)), sheet.getNumber("E1"), 1e-9);
    }
}
