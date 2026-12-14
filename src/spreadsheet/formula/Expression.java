package spreadsheet.formula;

import spreadsheet.Coordinate;

import java.util.Set;

/** A node of a formula tree (Composite pattern): it can compute its value. */
public interface Expression {

    double evaluate(CellValues values);

    /** Adds every cell this expression reads to refs (used for dependencies). */
    void collectReferences(Set<Coordinate> refs);
}
