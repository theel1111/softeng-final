package spreadsheet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Step 7: circular dependencies are refused and nothing changes. */
class CircularDependencyTest {

    @Test
    void selfReference() {
        Spreadsheet sheet = new Spreadsheet();
        assertThrows(CircularDependencyException.class, () -> sheet.setContent("A1", "=A1+1"));
        assertEquals("", sheet.getContentText("A1"));
    }

    @Test
    void pdfExample1() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=A2+A3");
        assertThrows(CircularDependencyException.class, () -> sheet.setContent("A2", "=A1*2"));
        assertEquals("", sheet.getContentText("A2"));
    }

    @Test
    void pdfExample2() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=A2+A3");
        sheet.setContent("A2", "=A4+A5");
        assertThrows(CircularDependencyException.class, () -> sheet.setContent("A4", "=A1*2"));
    }

    @Test
    void throughARange() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=SUMA(B1:B3)");
        assertThrows(CircularDependencyException.class, () -> sheet.setContent("B2", "=A1"));
    }

    @Test
    void refusedChangeKeepsThePreviousContent() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.setContent("A1", "=A2+1");
        sheet.setContent("A2", "5");
        assertThrows(CircularDependencyException.class, () -> sheet.setContent("A2", "=A1"));
        assertEquals("5", sheet.getContentText("A2"));
        assertEquals(6, sheet.getNumber("A1"));
    }
}
