package ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The menu commands: RF, C, E, L, S. */
class CommandProcessorTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final CommandProcessor processor = new CommandProcessor(new PrintStream(output, true));

    @Test
    void editAndCreate() {
        processor.execute("E A1 =1+2");
        processor.execute("E B1 hello world");     // content may contain spaces
        assertEquals(3, processor.getSpreadsheet().getNumber("A1"));
        assertEquals("hello world", processor.getSpreadsheet().getContentText("B1"));
        processor.execute("C");
        assertTrue(processor.getSpreadsheet().isEmpty());
    }

    @Test
    void errorsAreReportedNotThrown() {
        processor.execute("E A1 =1+");
        processor.execute("E 1A 5");
        processor.execute("E A1 =A1");
        processor.execute("L does/not/exist.s2v");
        processor.execute("Q");
        String text = output.toString();
        assertTrue(text.contains("Syntax error"), text);
        assertTrue(text.contains("Invalid cell coordinate"), text);
        assertTrue(text.contains("Circular dependency"), text);
        assertTrue(text.contains("File error"), text);
        assertTrue(text.contains("Unknown command"), text);
    }

    @Test
    void saveLoadAndReadCommandsFromFile(@TempDir Path dir) throws IOException {
        Path sheetFile = dir.resolve("sheet.s2v");
        Path commands = dir.resolve("commands.txt");
        Files.write(commands, List.of(
                "C",
                "E A1 =C1+C2",
                "E B1 4",
                "E C1 1",
                "E C2 2",
                "E B3 TOTAL",
                "E C3 =A1+B1",
                "S " + sheetFile), StandardCharsets.UTF_8);

        processor.execute("RF " + commands);
        assertEquals(List.of("=C1+C2;4;1", ";;2", ";TOTAL;=A1+B1"), Files.readAllLines(sheetFile));

        processor.execute("C");
        processor.execute("L " + sheetFile);
        assertEquals(7, processor.getSpreadsheet().getNumber("C3"));
    }

    @Test
    void exitStopsTheLoop() {
        assertFalse(processor.execute("X"));
        assertTrue(processor.execute("C"));
    }
}
