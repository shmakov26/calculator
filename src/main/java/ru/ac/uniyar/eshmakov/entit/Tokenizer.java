package ru.ac.uniyar.eshmakov.entit;

import java.util.ArrayList;
import java.util.List;

public final class Tokenizer {

    private Tokenizer() {
    }

    public static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        int n = input.length();
        boolean expectOperand = true;

        while (i < n) {
            char c = input.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
            } else if (c == '(' || c == ')') {
                i = handleParenthesis(c, i, tokens, expectOperand);
                expectOperand = (c == '(');
            } else if (isOperator(c)) {
                int[] result = handleOperator(input, i, tokens, expectOperand);
                i = result[0];
                expectOperand = (result[1] == 1);
            } else if (Character.isDigit(c) || c == '.') {
                i = handleNumber(input, i, tokens, expectOperand);
                expectOperand = false;
            } else {
                throw new IllegalArgumentException("Недопустимый символ: " + c);
            }
        }
        return tokens;
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private static int handleParenthesis(char c, int i, List<Token> tokens, boolean expectOperand) {
        if (c == '(') {
            tokens.add(new Token(Token.Type.L_PAREN, "("));
        } else {
            if (expectOperand) {
                throw new IllegalArgumentException("Неожиданная закрывающая скобка");
            }
            tokens.add(new Token(Token.Type.R_PAREN, ")"));
        }
        return i + 1;
    }

    private static int[] handleOperator(String input, int i, List<Token> tokens, boolean expectOperand) {
        char c = input.charAt(i);

        if (expectOperand && (c == '-' || c == '+')) {
            int start = i;
            int nextIdx = readNumber(input, i + 1);
            if (nextIdx == i + 1) {
                throw new IllegalArgumentException("Ожидалось число после унарного знака");
            }
            String value = input.substring(start, nextIdx).replaceAll("\\s+", "");
            tokens.add(new Token(Token.Type.NUMBER, value));
            return new int[]{nextIdx, 0};
        }

        if (expectOperand) {
            throw new IllegalArgumentException("Неожиданный оператор: " + c);
        }

        tokens.add(new Token(Token.Type.OPERATOR, String.valueOf(c)));
        return new int[]{i + 1, 1};
    }

    private static int handleNumber(String input, int i, List<Token> tokens, boolean expectOperand) {
        if (!expectOperand) {
            throw new IllegalArgumentException("Ожидался оператор, получено число");
        }
        int nextIdx = readNumber(input, i);
        tokens.add(new Token(Token.Type.NUMBER, input.substring(i, nextIdx)));
        return nextIdx;
    }

    private static int readNumber(String s, int i) {
        int n = s.length();
        int start = i;

        while (i < n && Character.isDigit(s.charAt(i))) {
            i++;
        }
        if (i < n && s.charAt(i) == '.') {
            i++;
            while (i < n && Character.isDigit(s.charAt(i))) {
                i++;
            }
        }
        if (i < n && s.charAt(i) == '/') {
            i++;
            while (i < n && Character.isDigit(s.charAt(i))) {
                i++;
            }
        }
        return Math.max(i, start);
    }
}