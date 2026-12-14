package spreadsheet.formula.parser;

import spreadsheet.Coordinate;
import spreadsheet.FormulaSyntaxException;
import spreadsheet.formula.Argument;
import spreadsheet.formula.BinaryOperation;
import spreadsheet.formula.Expression;
import spreadsheet.formula.Negation;
import spreadsheet.formula.Operator;
import spreadsheet.formula.Range;
import spreadsheet.formula.operands.CellReference;
import spreadsheet.formula.operands.NumericValue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Our own formula parser, using Dijkstra's Shunting Yard algorithm.
 *
 * 1. The tokens are reordered into postfix (Reverse Polish) order, respecting
 *    precedence (* / before + -), parentheses and function calls.
 *    "1+2*3" becomes [1 2 3 * +].
 * 2. The postfix list is turned into a tree of Expression nodes with a stack.
 *
 * Syntax errors (missing operands, unbalanced brackets, a range outside a function,
 * an unknown function...) throw FormulaSyntaxException.
 */
public class ShuntingYardParser {

    /** A unary minus, kept apart from the binary '-' because it takes one operand. */
    private static final String NEGATE = "neg";
    private static final int NEGATE_PRECEDENCE = 3;

    /** Marker put in the postfix list for a function call, with its argument count. */
    private static final class Call {
        final String name;
        final int argumentCount;

        Call(String name, int argumentCount) {
            this.name = name;
            this.argumentCount = argumentCount;
        }
    }

    private final Tokenizer tokenizer = new Tokenizer();

    /** Parses a formula; the leading '=' is optional. */
    public Expression parse(String formula) {
        String text = formula.trim();
        if (text.startsWith("=")) {
            text = text.substring(1);
        }
        List<Token> tokens = tokenizer.tokenize(text);
        if (tokens.isEmpty()) {
            throw new FormulaSyntaxException("empty formula");
        }
        return buildTree(toPostfix(tokens));
    }

    /** Step 1: infix tokens -> postfix list (Tokens, "neg" markers and Calls). */
    private List<Object> toPostfix(List<Token> tokens) {
        List<Object> output = new ArrayList<>();
        Deque<Object> stack = new ArrayDeque<>();           // operators, '(' and function names
        Deque<int[]> argumentCounts = new ArrayDeque<>();    // one counter per open function call
        boolean expectOperand = true;                       // true at the start, after an operator, '(' or ';'

        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            switch (t.getType()) {
                case NUMBER:
                case CELL:
                case RANGE:
                    if (!expectOperand) throw new FormulaSyntaxException("missing operator before '" + t.getText() + "'");
                    output.add(t);
                    expectOperand = false;
                    break;

                case FUNCTION:
                    if (!expectOperand) throw new FormulaSyntaxException("missing operator before '" + t.getText() + "'");
                    if (i + 1 >= tokens.size() || tokens.get(i + 1).getType() != Token.Type.LEFT_PAREN) {
                        throw new FormulaSyntaxException("'" + t.getText() + "' must be followed by '('");
                    }
                    stack.push(t);
                    break;

                case LEFT_PAREN:
                    if (!expectOperand) throw new FormulaSyntaxException("missing operator before '('");
                    boolean opensCall = !stack.isEmpty() && stack.peek() instanceof Token
                            && ((Token) stack.peek()).getType() == Token.Type.FUNCTION;
                    if (opensCall) {
                        boolean empty = i + 1 < tokens.size() && tokens.get(i + 1).getType() == Token.Type.RIGHT_PAREN;
                        argumentCounts.push(new int[]{empty ? 0 : 1});
                    }
                    stack.push(t);
                    expectOperand = true;
                    break;

                case SEPARATOR:
                    if (expectOperand) throw new FormulaSyntaxException("missing argument before ';'");
                    popUntilLeftParen(stack, output, "';' outside a function");
                    if (!isFunctionCallParen(stack)) throw new FormulaSyntaxException("';' outside a function");
                    argumentCounts.peek()[0]++;
                    expectOperand = true;
                    break;

                case RIGHT_PAREN:
                    boolean emptyCall = expectOperand && i > 0 && tokens.get(i - 1).getType() == Token.Type.LEFT_PAREN
                            && isFunctionCallParen(stack);
                    if (expectOperand && !emptyCall) throw new FormulaSyntaxException("missing operand before ')'");
                    popUntilLeftParen(stack, output, "unbalanced ')'");
                    boolean wasCall = isFunctionCallParen(stack);
                    stack.pop(); // the '('
                    if (wasCall) {
                        Token function = (Token) stack.pop();
                        output.add(new Call(function.getText(), argumentCounts.pop()[0]));
                    }
                    expectOperand = false;
                    break;

                case OPERATOR:
                    String op = t.getText();
                    if (expectOperand) {
                        if (op.equals("-")) {
                            stack.push(NEGATE);           // unary minus
                        } else if (!op.equals("+")) {      // unary plus is simply ignored
                            throw new FormulaSyntaxException("missing operand before '" + op + "'");
                        }
                        break;
                    }
                    int precedence = new Operator(op.charAt(0)).getPrecedence();
                    while (!stack.isEmpty() && precedenceOf(stack.peek()) >= precedence) {
                        output.add(stack.pop());        // left-associative: pop equal precedence too
                    }
                    stack.push(t);
                    expectOperand = true;
                    break;

                default:
                    throw new FormulaSyntaxException("unexpected '" + t.getText() + "'");
            }
        }
        if (expectOperand) throw new FormulaSyntaxException("the formula ends without an operand");
        while (!stack.isEmpty()) {
            Object top = stack.pop();
            if (top instanceof Token && ((Token) top).getType() == Token.Type.LEFT_PAREN) {
                throw new FormulaSyntaxException("missing ')'");
            }
            output.add(top);
        }
        return output;
    }

    /** Step 2: postfix list -> tree. Operands are pushed; each operator or call pops what it needs. */
    private Expression buildTree(List<Object> postfix) {
        List<Object> nodes = new ArrayList<>();  // built nodes: Expressions, or a Range (only valid as an argument)
        for (Object item : postfix) {
            if (item instanceof Token) {
                Token t = (Token) item;
                switch (t.getType()) {
                    case NUMBER:
                        nodes.add(new NumericValue(Double.parseDouble(t.getText())));
                        break;
                    case CELL:
                        nodes.add(new CellReference(toCoordinate(t.getText())));
                        break;
                    case RANGE:
                        String[] corners = t.getText().split(":");
                        nodes.add(new Range(toCoordinate(corners[0]), toCoordinate(corners[1])));
                        break;
                    case OPERATOR:
                        Expression right = asExpression(pop(nodes));
                        Expression left = asExpression(pop(nodes));
                        nodes.add(new BinaryOperation(new Operator(t.getText().charAt(0)), left, right));
                        break;
                    default:
                        throw new FormulaSyntaxException("unexpected '" + t.getText() + "'");
                }
            } else if (NEGATE.equals(item)) {
                nodes.add(new Negation(asExpression(pop(nodes))));
            } else {
                Call call = (Call) item;
                List<Argument> arguments = new ArrayList<>();
                for (int k = 0; k < call.argumentCount; k++) {
                    arguments.add(asArgument(pop(nodes)));
                }
                Collections.reverse(arguments);
                nodes.add(FunctionFactory.create(call.name, arguments));
            }
        }
        if (nodes.size() != 1) {
            throw new FormulaSyntaxException("malformed formula");
        }
        return asExpression(nodes.get(0));
    }

    private static Object pop(List<Object> nodes) {
        if (nodes.isEmpty()) throw new FormulaSyntaxException("missing operand");
        return nodes.remove(nodes.size() - 1);
    }

    private static Expression asExpression(Object node) {
        if (node instanceof Range) {
            throw new FormulaSyntaxException("a range (" + node + ") can only be used inside a function");
        }
        return (Expression) node;
    }

    private static Argument asArgument(Object node) {
        if (node instanceof Argument) return (Argument) node;
        // an expression such as A1+2 used as an argument: wrap it so it yields one value
        Expression e = (Expression) node;
        return new ExpressionArgument(e);
    }

    private static Coordinate toCoordinate(String text) {
        try {
            return Coordinate.parse(text);
        } catch (IllegalArgumentException e) {
            throw new FormulaSyntaxException("invalid cell '" + text + "'");
        }
    }

    private static void popUntilLeftParen(Deque<Object> stack, List<Object> output, String error) {
        while (!stack.isEmpty() && !(stack.peek() instanceof Token && ((Token) stack.peek()).getType() == Token.Type.LEFT_PAREN)) {
            output.add(stack.pop());
        }
        if (stack.isEmpty()) throw new FormulaSyntaxException(error);
    }

    /** True if the '(' on top of the stack opens a function call (a function name sits just under it). */
    private static boolean isFunctionCallParen(Deque<Object> stack) {
        if (stack.size() < 2) return false;
        Object[] items = stack.toArray();
        return items[1] instanceof Token && ((Token) items[1]).getType() == Token.Type.FUNCTION;
    }

    private static int precedenceOf(Object stackItem) {
        if (NEGATE.equals(stackItem)) return NEGATE_PRECEDENCE;
        if (stackItem instanceof Token && ((Token) stackItem).getType() == Token.Type.OPERATOR) {
            return new Operator(((Token) stackItem).getText().charAt(0)).getPrecedence();
        }
        return -1; // '(' and function names stop the popping
    }
}
