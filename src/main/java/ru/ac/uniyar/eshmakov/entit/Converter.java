package ru.ac.uniyar.eshmakov.entit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Converter {

    private Converter() {
    }

    private static int precedence(String op) {
        return switch (op) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            default -> throw new IllegalArgumentException("Неизвестный оператор: " + op);
        };
    }

    public static List<Token> toRPN(List<Token> tokens) {
        List<Token> output = new ArrayList<>();
        Deque<Token> stack = new ArrayDeque<>();

        for (Token t : tokens) {
            switch (t.getType()) {
                case NUMBER -> output.add(t);
                case OPERATOR -> processOperator(t, output, stack);
                case L_PAREN -> stack.push(t);
                case R_PAREN -> processRightParenthesis(output, stack);
                default -> throw new IllegalArgumentException("Неизвестный тип токена: " + t.getType());
            }
        }

        processRemainingStack(output, stack);
        return output;
    }

    private static void processOperator(Token t, List<Token> output, Deque<Token> stack) {
        while (shouldPopBeforePush(t, stack)) {
            output.add(stack.pop());
        }
        stack.push(t);
    }

    private static boolean shouldPopBeforePush(Token current, Deque<Token> stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Token top = stack.peek();
        return top.getType() == Token.Type.OPERATOR
                && precedence(top.getValue()) >= precedence(current.getValue());
    }

    private static void processRightParenthesis(List<Token> output, Deque<Token> stack) {
        while (!stack.isEmpty() && stack.peek().getType() != Token.Type.L_PAREN) {
            output.add(stack.pop());
        }
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Несбалансированные скобки");
        }
        stack.pop();
    }

    private static void processRemainingStack(List<Token> output, Deque<Token> stack) {
        while (!stack.isEmpty()) {
            Token t = stack.pop();
            if (t.getType() == Token.Type.L_PAREN) {
                throw new IllegalArgumentException("Несбалансированные скобки");
            }
            output.add(t);
        }
    }
}