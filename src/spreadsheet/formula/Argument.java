package spreadsheet.formula;

import spreadsheet.Coordinate;

import java.util.List;
import java.util.Set;

/** Something that can go inside a function's brackets: a number, a cell, a range or another function. */
public interface Argument {

    /** Adds the numbers this argument stands for (a range can stand for many). */
    void collectValues(CellValues values, List<Double> out);

    void collectReferences(Set<Coordinate> refs);
}
