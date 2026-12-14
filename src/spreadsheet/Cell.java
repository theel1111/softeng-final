package spreadsheet;

import spreadsheet.content.Content;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * One cell of the spreadsheet: an address, a content, and for formulas the last computed value
 * (or the error that prevented computing it).
 */
public class Cell {

    private final Coordinate coordinate;
    private Content content;
    /** Cells this cell's formula reads (empty for numbers and text). */
    private Set<Coordinate> dependsOn = new LinkedHashSet<>();
    private double value;
    private String error;

    public Cell(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public Content getContent() {
        return content;
    }

    void setContent(Content content) {
        this.content = content;
    }

    public boolean isEmpty() {
        return content == null;
    }

    /** The content as text, or "" if the cell is empty. */
    public String getContentText() {
        return content == null ? "" : content.getText();
    }

    public Set<Coordinate> getDependsOn() {
        return Collections.unmodifiableSet(dependsOn);
    }

    void setDependsOn(Set<Coordinate> cells) {
        this.dependsOn = new LinkedHashSet<>(cells);
    }

    /** The last computed value of a formula. Only meaningful when hasError() is false. */
    double getValue() {
        return value;
    }

    void setValue(double value) {
        this.value = value;
        this.error = null;
    }

    public boolean hasError() {
        return error != null;
    }

    public String getError() {
        return error;
    }

    void setError(String error) {
        this.error = error;
    }
}
