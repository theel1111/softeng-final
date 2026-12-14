package spreadsheet.content;

import spreadsheet.ContentException;

/** A text stored in a cell, e.g. a header like "TOTAL". */
public class TextContent extends Content {

    private static final String NUMBER = "[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?";

    private final String text;

    public TextContent(String text) {
        this.text = text;
    }

    @Override
    public String getText() {
        return text;
    }

    /**
     * The text as a number, as the project statement requires:
     * "" -> 0, a textual number ("1.2") -> that number, anything else -> error.
     */
    public double asNumber() {
        String t = text.trim();
        if (t.isEmpty()) return 0;
        if (t.matches(NUMBER)) return Double.parseDouble(t);
        throw new ContentException("'" + text + "' is text, not a number");
    }
}
