package spreadsheet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Steps 5-6: formulas in cells, cell references and recomputing dependent cells. */
class CellReferenceTest {

    /** The example from the project statement. */
    private static Spreadsheet pdfExample() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=C1+C2");
        sheet.setContent("B1", "4");
        sheet.setContent("C1", "1");
        sheet.setContent("C2", "2");
        sheet.setContent("B3", "TOTAL");
        sheet.setContent("C3", "=A1+B1");
        return sheet;
    }

    @Test
    void pdfExampleValues() {
        Spreadsheet sheet = pdfExample();
        assertEquals(3, sheet.getNumber("A1"));
        assertEquals(7, sheet.getNumber("C3"));
        assertEquals("=A1+B1", sheet.getContentText("C3"));
        assertEquals("7", sheet.getValueText("C3"));
    }

    @Test
    void changingACellRecomputesItsDependentsInOrder() {
        Spreadsheet sheet = pdfExample();
        sheet.setContent("C1", "10");
        assertEquals(12, sheet.getNumber("A1"));
        assertEquals(16, sheet.getNumber("C3"));
    }

    @Test
    void formulaWrittenBeforeTheCellsItUses() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=B1*2");
        assertEquals(0, sheet.getNumber("A1")); // empty cell counts as 0
        sheet.setContent("B1", "21");
        assertEquals(42, sheet.getNumber("A1"));
    }

    @Test
    void clearingACellRecomputesDependents() {
        Spreadsheet sheet = pdfExample();
        sheet.setContent("C2", "");
        assertEquals(1, sheet.getNumber("A1"));
        assertEquals(5, sheet.getNumber("C3"));
    }

    @Test
    void replacingAFormulaDropsItsOldDependencies() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=B1");
        sheet.setContent("A1", "5");
        sheet.setContent("B1", "=A1"); // no longer circular: A1 is a number now
        assertEquals(5, sheet.getNumber("B1"));
    }

    @Test
    void textUsedInAFormulaIsAnError() {
        Spreadsheet sheet = pdfExample();
        sheet.setContent("D1", "=B3+1");
        assertEquals("#ERROR", sheet.getValueText("D1"));
        assertTrue(sheet.getCell(Coordinate.parse("D1")).hasError());
        sheet.setContent("B3", "5");      // fixing the text fixes the formula
        assertEquals(6, sheet.getNumber("D1"));
    }

    @Test
    void textToNumberConversionRules() {
        assertEquals(0, new spreadsheet.content.TextContent("").asNumber());
        assertEquals(1.2, new spreadsheet.content.TextContent("1.2").asNumber());
        assertThrows(ContentException.class, () -> new spreadsheet.content.TextContent("TOTAL").asNumber());
    }

    @Test
    void anErrorPropagatesToDependentCells() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=1/0");
        sheet.setContent("A2", "=A1+1");
        assertEquals("#ERROR", sheet.getValueText("A1"));
        assertEquals("#ERROR", sheet.getValueText("A2"));
        sheet.setContent("A1", "=1/2");
        assertEquals(1.5, sheet.getNumber("A2"));
    }

    @Test
    void syntaxErrorLeavesTheCellUnchanged() {
        Spreadsheet sheet = pdfExample();
        assertThrows(FormulaSyntaxException.class, () -> sheet.setContent("A1", "=C1+"));
        assertEquals("=C1+C2", sheet.getContentText("A1"));
        assertEquals(3, sheet.getNumber("A1"));
    }
}
