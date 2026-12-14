package ui;

import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;
import spreadsheet.SpreadsheetException;
import spreadsheet.io.S2VStorage;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Runs the menu commands. It knows nothing about the console: input arrives as command lines
 * and messages go to a PrintStream, so a GUI could reuse it (or replace it) with no change to the logic.
 *
 * Commands:
 *   RF <text file pathname>                  read commands from a file, one per line
 *   C                                        create a new spreadsheet
 *   E <cell coordinate> <new cell content>   edit a cell (empty content clears it)
 *   L <S2V file pathname>                    load a spreadsheet from a file
 *   S <S2V file pathname>                    save the spreadsheet to a file
 */
public class CommandProcessor {

    public static final String MENU = String.join(System.lineSeparator(),
            "RF <text file pathname>: Read commands from file.",
            "C: Create a New Spreadsheet.",
            "E <cell coordinate> <new cell content>: Edit a cell.",
            "L <S2V file pathname>: Load a Spreadsheet from a file.",
            "S <S2V file pathname>: Save the Spreadsheet to a file.",
            "X: Exit.");

    private final PrintStream out;
    private Spreadsheet sheet = new Spreadsheet();
    private int fileDepth = 0;

    public CommandProcessor(PrintStream out) {
        this.out = out;
    }

    public Spreadsheet getSpreadsheet() {
        return sheet;
    }

    /** Runs one command line. Returns false when the user asked to exit. Errors are reported, never thrown. */
    public boolean execute(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) return true;
        String[] parts = trimmed.split("\\s+", 2);
        String command = parts[0].toUpperCase();
        String argument = parts.length > 1 ? parts[1].trim() : "";
        try {
            switch (command) {
                case "RF": readFile(argument); break;
                case "C": sheet = new Spreadsheet(); out.println("New spreadsheet created."); break;
                case "E": edit(argument); break;
                case "L": load(argument); break;
                case "S": save(argument); break;
                case "X": return false;
                default: out.println("Unknown command: " + parts[0]);
            }
        } catch (SpreadsheetException | IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            out.println("File error: " + e.getMessage());
        }
        return true;
    }

    private void edit(String argument) {
        String[] parts = argument.split("\\s+", 2);
        if (parts[0].isEmpty()) throw new IllegalArgumentException("usage: E <cell coordinate> <new cell content>");
        Coordinate coordinate = Coordinate.parse(parts[0]);
        sheet.setContent(coordinate, parts.length > 1 ? parts[1] : "");
        out.println(SpreadsheetPrinter.print(sheet));
    }

    private void load(String path) throws IOException {
        requirePath(path, "L <S2V file pathname>");
        sheet = S2VStorage.load(Path.of(path)); // the current sheet is kept if loading fails
        out.println("Loaded " + path);
        out.println(SpreadsheetPrinter.print(sheet));
    }

    private void save(String path) throws IOException {
        requirePath(path, "S <S2V file pathname>");
        S2VStorage.save(sheet, Path.of(path));
        out.println("Saved " + path);
    }

    private void readFile(String path) throws IOException {
        requirePath(path, "RF <text file pathname>");
        if (fileDepth >= 10) throw new IllegalArgumentException("too many nested RF commands");
        List<String> lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        fileDepth++;
        try {
            for (String line : lines) {
                out.println("> " + line);
                if (!execute(line)) break;
            }
        } finally {
            fileDepth--;
        }
    }

    private static void requirePath(String path, String usage) {
        if (path.isEmpty()) throw new IllegalArgumentException("usage: " + usage);
    }
}
