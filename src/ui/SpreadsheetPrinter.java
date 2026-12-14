package ui;

import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;

/** Draws the spreadsheet as a text grid of cell values. Only presentation, no logic. */
public final class SpreadsheetPrinter {

    private static final int WIDTH = 12;

    private SpreadsheetPrinter() {
    }

    public static String print(Spreadsheet sheet) {
        if (sheet.isEmpty()) {
            return "(empty spreadsheet)";
        }
        StringBuilder out = new StringBuilder(String.format("%4s", ""));
        for (int col = 1; col <= sheet.getMaxColumn(); col++) {
            out.append(String.format(" %-" + WIDTH + "s", Coordinate.columnName(col)));
        }
        for (int row = 1; row <= sheet.getMaxRow(); row++) {
            out.append(System.lineSeparator()).append(String.format("%4d", row));
            for (int col = 1; col <= sheet.getMaxColumn(); col++) {
                String text = sheet.getValueText(Coordinate.of(col, row));
                if (text.length() > WIDTH) text = text.substring(0, WIDTH - 1) + "…";
                out.append(String.format(" %-" + WIDTH + "s", text));
            }
        }
        return out.toString();
    }
}
