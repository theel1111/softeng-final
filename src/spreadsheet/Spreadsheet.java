package spreadsheet;

import spreadsheet.content.Content;
import spreadsheet.content.FormulaContent;
import spreadsheet.content.NumericalContent;
import spreadsheet.content.TextContent;
import spreadsheet.formula.CellValues;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A spreadsheet: its non-empty cells, looked up by coordinate, plus the dependency graph between them.
 *
 * - A map is used instead of a 2D array because the grid has no fixed size and most cells are empty.
 * - "dependents" is the reverse of each cell's dependsOn: for C1 it lists the formulas that read C1.
 *   When a cell changes, only it and the cells that (directly or indirectly) depend on it are
 *   recomputed, in dependency order, never the whole sheet.
 * - A formula that would create a circular dependency is rejected before anything changes.
 */
public class Spreadsheet implements CellValues {

    private final Map<Coordinate, Cell> cells = new HashMap<>();
    private final Map<Coordinate, Set<Coordinate>> dependents = new HashMap<>();

    // ---------------------------------------------------------------- editing

    /**
     * Sets the content of a cell from the text the user typed. Empty text clears the cell.
     *
     * @throws FormulaSyntaxException      the formula cannot be parsed (nothing changes)
     * @throws CircularDependencyException the formula would depend on itself (nothing changes)
     */
    public void setContent(Coordinate coordinate, String text) {
        Content content = Content.fromText(text); // parses formulas: a syntax error stops here
        Set<Coordinate> newRefs = content instanceof FormulaContent
                ? ((FormulaContent) content).references()
                : Collections.emptySet();
        for (Coordinate ref : newRefs) {
            if (ref.equals(coordinate) || reaches(ref, coordinate, new HashSet<>())) {
                throw new CircularDependencyException(coordinate);
            }
        }

        Cell cell = cells.get(coordinate);
        if (cell != null) {
            for (Coordinate old : cell.getDependsOn()) {
                Set<Coordinate> users = dependents.get(old);
                if (users != null) users.remove(coordinate);
            }
        }
        for (Coordinate ref : newRefs) {
            dependents.computeIfAbsent(ref, k -> new HashSet<>()).add(coordinate);
        }

        if (content == null) {
            cells.remove(coordinate);
        } else {
            if (cell == null) {
                cell = new Cell(coordinate);
                cells.put(coordinate, cell);
            }
            cell.setContent(content);
            cell.setDependsOn(newRefs);
        }
        recomputeFrom(coordinate);
    }

    public void setContent(String coordinate, String text) {
        setContent(Coordinate.parse(coordinate), text);
    }

    /** True if "from" reads "target", directly or through other formulas. */
    private boolean reaches(Coordinate from, Coordinate target, Set<Coordinate> visited) {
        if (from.equals(target)) return true;
        if (!visited.add(from)) return false;
        Cell cell = cells.get(from);
        if (cell == null) return false;
        for (Coordinate next : cell.getDependsOn()) {
            if (reaches(next, target, visited)) return true;
        }
        return false;
    }

    /** Recomputes the changed cell and every cell depending on it, each after the cells it reads. */
    private void recomputeFrom(Coordinate changed) {
        List<Coordinate> postOrder = new ArrayList<>();
        collectDependents(changed, new HashSet<>(), postOrder);
        Collections.reverse(postOrder); // reverse post-order of a DFS = topological order
        for (Coordinate c : postOrder) {
            Cell cell = cells.get(c);
            if (cell != null && cell.getContent() instanceof FormulaContent) {
                evaluate(cell);
            }
        }
    }

    private void collectDependents(Coordinate c, Set<Coordinate> visited, List<Coordinate> postOrder) {
        if (!visited.add(c)) return;
        for (Coordinate d : dependents.getOrDefault(c, Collections.emptySet())) {
            collectDependents(d, visited, postOrder);
        }
        postOrder.add(c);
    }

    private void evaluate(Cell cell) {
        try {
            cell.setValue(((FormulaContent) cell.getContent()).getTree().evaluate(this));
        } catch (SpreadsheetException e) {
            cell.setError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- reading

    /** The cell at this coordinate, or null if it is empty. */
    public Cell getCell(Coordinate coordinate) {
        return cells.get(coordinate);
    }

    /** The content of a cell as typed (e.g. "=A1+B1", not its value), or "" if empty. */
    public String getContentText(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? "" : cell.getContentText();
    }

    public String getContentText(String coordinate) {
        return getContentText(Coordinate.parse(coordinate));
    }

    /**
     * The value of a cell as a number: a number is itself, a formula is its result,
     * a text is converted ("" -> 0, "1.2" -> 1.2, other text -> ContentException), an empty cell is 0.
     */
    @Override
    public double numberAt(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        if (cell == null) return 0;
        Content content = cell.getContent();
        if (content instanceof NumericalContent) return ((NumericalContent) content).getNum();
        if (content instanceof TextContent) return ((TextContent) content).asNumber();
        if (cell.hasError()) throw new ContentException(coordinate + " has an error: " + cell.getError());
        return cell.getValue();
    }

    public double getNumber(String coordinate) {
        return numberAt(Coordinate.parse(coordinate));
    }

    @Override
    public boolean isEmpty(Coordinate coordinate) {
        return !cells.containsKey(coordinate);
    }

    /** The value of a cell as text: numbers without a needless ".0", text as is, "#ERROR" for a failed formula. */
    public String getValueText(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        if (cell == null) return "";
        Content content = cell.getContent();
        if (content instanceof FormulaContent) {
            return cell.hasError() ? "#ERROR" : formatNumber(cell.getValue());
        }
        return content.getText();
    }

    public String getValueText(String coordinate) {
        return getValueText(Coordinate.parse(coordinate));
    }

    public static String formatNumber(double n) {
        return new NumericalContent(n).getText();
    }

    public Collection<Cell> getCells() {
        return Collections.unmodifiableCollection(cells.values());
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }

    /** The highest row number that has a non-empty cell (0 if the sheet is empty). */
    public int getMaxRow() {
        int max = 0;
        for (Coordinate c : cells.keySet()) max = Math.max(max, c.getRow());
        return max;
    }

    /** The highest column number that has a non-empty cell (0 if the sheet is empty). */
    public int getMaxColumn() {
        int max = 0;
        for (Coordinate c : cells.keySet()) max = Math.max(max, c.getColumnIndex());
        return max;
    }
}
