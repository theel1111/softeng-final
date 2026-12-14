# softeng-final

Software Engineering (UPC) final project: a console-based spreadsheet.

## Deliverable 1: Analysis

### Domain model

![Domain model](docs/domainModel.png)

Source: [`domainModel.drawio`](docs/domainModel.drawio)

### Use cases

Actor: **User**

| #   | Use case                            | Notes                                                                                                      |
| --- | ----------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| UC1 | Create new spreadsheet              |                                                                                                            |
| UC2 | Edit cell (number / text / formula) | Error flows: invalid coordinate, formula syntax error, circular dependency, text not convertible to number |
| UC3 | Show spreadsheet                    | Contents and computed values                                                                               |
| UC4 | Save spreadsheet to S2V file        | Error flow: file can't be written                                                                          |
| UC5 | Load spreadsheet from S2V file      | Error flow: file not found / invalid S2V                                                                   |
| UC6 | Exit program                        |                                                                                                            |

Full descriptions (preconditions, main flows, error flows, postconditions): [`docs/useCases.md`](docs/useCases.md)

### Use case diagram

![Use case diagram](docs/useCaseDiagram.png)

Source: [`useCaseDiagram.drawio`](docs/useCaseDiagram.drawio)

## Deliverable 2: Domain model implementation + load/save

Due Wed 25 Nov 23:59. Scope: the Java classes for the domain model, plus loading and saving spreadsheets (S2V) and setting/viewing cell **content**. No formula evaluation yet.

### Step 1: spreadsheet data structure ✅

Stores numbers, text and formulas in cells, without calculating anything.

| Class                                                     | Responsibility                                                                                                                       |
| --------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------ |
| `Coordinate`                                            | Cell address (column letters + row number). Parses `"AB12"`, converts columns `A`=1 … `Z`=26, `AA`=27                       |
| `Content`                                               | Abstract cell content. `Content.fromText` decides the type: starts with `=` → formula, a valid number → number, otherwise text |
| `NumericalContent`, `TextContent`, `FormulaContent` | The three content types. `FormulaContent` keeps the expression text (from step 3 it also holds the parsed formula tree)                                                   |
| `Cell`                                                  | A coordinate plus its content (empty when there is none)                                                                             |
| `Spreadsheet`                                           | The non-empty cells, stored in a `Map<Coordinate, Cell>`. `setContent("C3", "=A1+B1")`, `getContentText("C3")`                 |
| `formula/…`                                            | The formula pieces from the domain model (filled in from step 3)                                                |

**Design notes**

- Cells are stored in a **map**, not a 2D array: the grid has no fixed size (columns go A…Z, AA, …) and most cells are empty.
- `Operand` and `Argument` are **interfaces**: `NumericValue`, `CellReference` and `Function` are both in the domain model, and a Java class can only extend one class.

**Tests:** `test/spreadsheet/SpreadsheetTest.java` (coordinates, content types, setting and viewing content).

### Step 2: load and save spreadsheets (S2V) ✅

Reads and writes spreadsheets in S2V format, and adds a text menu to set and view cell content.

| Class           | Responsibility                                                                                                                                                                                                                                                |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `S2VStorage`  | `save(sheet, path)` and `load(path)`. One line per row, cells separated by `;`, empty cells left empty, each row ending at its last non-empty cell. Inside formulas, the `;` between function arguments is stored as `,` and converted back on load |
| `ConsoleMenu` | Text menu for the use cases (replaced by the command menu in the final delivery)                                                                                                                            |

Example: the PDF's sample spreadsheet saves as

```
=C1+C2;4;1
;;2
;TOTAL;=A1+B1
```

**Design notes**

- `ConsoleMenu` only talks to the user; the logic is in `Spreadsheet` and `S2VStorage`, so the console could be replaced by a GUI without touching them (a requirement in the PDF).
- Load builds a new `Spreadsheet` and only replaces the current one if reading succeeds.

**Tests:** `test/spreadsheet/io/S2VStorageTest.java` (saving the PDF example, the `;` ↔ `,` conversion, save → load gives back the same contents).

## Final delivery: formula evaluation, functions, own parser

Source code due Wed 16 Dec 23:57 on Atenea. All ten steps are done; the provided parser (`expression-factory.jar`) is **not** used: formulas are parsed by our own Shunting Yard implementation.

| Step | What | Where |
|---|---|---|
| 3 | Formulas are trees of nodes (Composite pattern) that compute their value | `formula/Expression`, `BinaryOperation`, `Negation`, `Operator` |
| 4 | Unit tests with hand-built trees (`1+2`, `3*5+4`, …) | `test/spreadsheet/formula/ExpressionTest` |
| 5 | Formulas typed in cells are parsed and evaluated | `content/FormulaContent`, `Spreadsheet` |
| 6 | Cell references; when a cell changes, only it and the cells depending on it are recomputed, in dependency order | `Spreadsheet` (dependency graph) |
| 7 | Circular dependencies are detected and the change is refused | `Spreadsheet`, `CircularDependencyException` |
| 8 | `SUMA`, `MIN`, `MAX`, `PROMEDIO` (Template Method: each function only defines `compute`) | `formula/operands/Function`, `formula/functions/` |
| 9 | Ranges (`A1:B3`) as function arguments | `formula/Range` |
| 10 | Our own parser: tokenizer + Shunting Yard to postfix + tree building | `formula/parser/` |
| — | Command menu (`RF`, `C`, `E`, `L`, `S`) | `ui/CommandProcessor`, `ui/ConsoleMenu` |

### Project structure

```
src/
├── spreadsheet/
│   ├── Spreadsheet, Cell, Coordinate         the grid and its dependency graph
│   ├── SpreadsheetException + subclasses     FormulaSyntax, CircularDependency, Content errors
│   ├── content/        Content, NumericalContent, TextContent, FormulaContent
│   ├── formula/        Expression, Operand, Argument, Operator, BinaryOperation, Negation, Range, CellValues
│   │   ├── operands/   NumericValue, CellReference, Function
│   │   ├── functions/  Suma, Min, Max, Promedio
│   │   └── parser/     Token, Tokenizer, ShuntingYardParser, FunctionFactory
│   └── io/             S2VStorage
└── ui/                 CommandProcessor, ConsoleMenu, SpreadsheetPrinter
test/                   unit tests, same packages as src/
docs/                   Deliverable 1 diagrams, use cases, testing SOP
```

### How formulas work

1. **Tokenizer** splits `=SUMA(A1:B2;3)*2` into `SUMA ( A1:B2 ; 3 ) * 2`. Both `;` and `,` separate arguments (`,` is how S2V files store them).
2. **Shunting Yard** reorders the tokens into postfix order following precedence (`* /` before `+ -`, left-associative), parentheses, unary minus and function calls: `1+2*3` → `1 2 3 * +`.
3. The postfix list is turned into a **tree of nodes** with a stack. A range is only accepted as a function argument.
4. Evaluating the root node computes the value; each `CellReference` asks the spreadsheet for that cell's value.

### Values and errors

- An **empty cell** counts as 0 in a calculation. Inside a range or as a function argument it is skipped (so it doesn't lower a `PROMEDIO`).
- A **text cell** used as a number follows the statement's rule: a textual number (`"1.2"`) is converted, any other text is an error.
- A formula whose value cannot be computed (text, division by zero, an error in a cell it uses) shows `#ERROR`; it recovers as soon as the cause is fixed.
- A **syntax error** or a **circular dependency** is refused when the cell is edited: the cell keeps its previous content.
- **Loading** an S2V file computes every value; a file containing a syntax error or a circular dependency is refused, and the current spreadsheet is kept.

### Commands

```
RF <text file pathname>: Read commands from file.
C: Create a New Spreadsheet.
E <cell coordinate> <new cell content>: Edit a cell.
L <S2V file pathname>: Load a Spreadsheet from a file.
S <S2V file pathname>: Save the Spreadsheet to a file.
X: Exit.
```

`E` takes the rest of the line as the content, so text with spaces works (`E B3 Total sales`); `E A1` with no content clears the cell. After each change the spreadsheet is printed with its values. `CommandProcessor` has no console code, so a GUI could reuse it.

### How to run

- Tests: right-click `test` → **Run 'All Tests'** (44 tests).
- The program: run `ui/ConsoleMenu` (green ▶ next to `main`).

See [`docs/testing-sop.md`](docs/testing-sop.md) for how tests are written in this project.
