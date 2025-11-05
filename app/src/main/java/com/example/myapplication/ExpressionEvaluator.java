package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * 表达式计算引擎
 * 支持基础四则运算和科学计算函数
 */
public class ExpressionEvaluator {
    
    private static final String OPERATORS = "+-×÷";
    private static final String FUNCTIONS = "sin,cos,tan,ln,log,sqrt,asin,acos,atan";
    
    /**
     * 计算表达式结果
     * @param expression 表达式字符串
     * @return 计算结果
     * @throws Exception 计算异常
     */
    public static String evaluate(String expression) throws Exception {
        if (expression == null || expression.trim().isEmpty()) {
            return "0";
        }
        
        expression = expression.trim();
        expression = normalizeExpression(expression);
        
        // 验证表达式
        validateExpression(expression);
        
        // 解析并计算
        double result = evaluateExpression(expression);
        
        // 格式化结果
        return formatResult(result);
    }
    
    /**
     * 标准化表达式
     */
    private static String normalizeExpression(String expr) {
        // 替换百分号为除以100
        expr = expr.replace("%", "/100");
        // 替换π
        expr = expr.replace("π", String.valueOf(Math.PI));
        // 替换e
        expr = expr.replace("e", String.valueOf(Math.E));
        return expr;
    }
    
    /**
     * 验证表达式合法性
     */
    private static void validateExpression(String expr) throws Exception {
        // 检查括号匹配
        int brackets = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') brackets++;
            if (c == ')') brackets--;
            if (brackets < 0) {
                throw new Exception("括号不匹配");
            }
        }
        if (brackets != 0) {
            throw new Exception("括号不匹配");
        }
        
        // 检查是否以运算符结尾
        if (expr.length() > 0) {
            char last = expr.charAt(expr.length() - 1);
            if (OPERATORS.indexOf(last) >= 0) {
                throw new Exception("表达式格式错误");
            }
        }
    }
    
    /**
     * 计算表达式
     */
    private static double evaluateExpression(String expr) throws Exception {
        List<String> tokens = tokenize(expr);
        List<String> postfix = infixToPostfix(tokens);
        return evaluatePostfix(postfix);
    }
    
    /**
     * 词法分析：将表达式分解为token
     */
    private static List<String> tokenize(String expr) throws Exception {
        List<String> tokens = new ArrayList<>();
        StringBuilder number = new StringBuilder();
        
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            
            if (Character.isDigit(c) || c == '.') {
                number.append(c);
            } else if (c == ' ') {
                continue;
            } else {
                if (number.length() > 0) {
                    tokens.add(number.toString());
                    number = new StringBuilder();
                }
                
                // 检查是否为函数
                if (Character.isLetter(c)) {
                    StringBuilder func = new StringBuilder();
                    while (i < expr.length() && Character.isLetter(expr.charAt(i))) {
                        func.append(expr.charAt(i));
                        i++;
                    }
                    i--;
                    tokens.add(func.toString());
                } else if (OPERATORS.indexOf(c) >= 0) {
                    // 处理负号
                    if (c == '-' && (tokens.isEmpty() || 
                        tokens.get(tokens.size() - 1).equals("(") ||
                        isOperator(tokens.get(tokens.size() - 1)))) {
                        number.append(c);
                    } else {
                        tokens.add(String.valueOf(c));
                    }
                } else if (c == '(' || c == ')') {
                    tokens.add(String.valueOf(c));
                }
            }
        }
        
        if (number.length() > 0) {
            tokens.add(number.toString());
        }
        
        return tokens;
    }
    
    /**
     * 中缀表达式转后缀表达式
     */
    private static List<String> infixToPostfix(List<String> tokens) throws Exception {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();
        
        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if (isFunction(token)) {
                operators.push(token);
            } else if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }
                if (!operators.isEmpty()) {
                    operators.pop(); // 移除左括号
                }
                // 如果栈顶是函数，也弹出
                if (!operators.isEmpty() && isFunction(operators.peek())) {
                    output.add(operators.pop());
                }
            } else if (isOperator(token)) {
                while (!operators.isEmpty() && 
                       !operators.peek().equals("(") &&
                       getPrecedence(operators.peek()) >= getPrecedence(token)) {
                    output.add(operators.pop());
                }
                operators.push(token);
            }
        }
        
        while (!operators.isEmpty()) {
            output.add(operators.pop());
        }
        
        return output;
    }
    
    /**
     * 计算后缀表达式
     */
    private static double evaluatePostfix(List<String> postfix) throws Exception {
        Stack<Double> stack = new Stack<>();
        
        for (String token : postfix) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (isFunction(token)) {
                if (stack.isEmpty()) {
                    throw new Exception("表达式错误");
                }
                double value = stack.pop();
                stack.push(applyFunction(token, value));
            } else if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new Exception("表达式错误");
                }
                double b = stack.pop();
                double a = stack.pop();
                stack.push(applyOperator(token, a, b));
            }
        }
        
        if (stack.size() != 1) {
            throw new Exception("表达式错误");
        }
        
        return stack.pop();
    }
    
    /**
     * 应用函数
     */
    private static double applyFunction(String func, double value) throws Exception {
        switch (func) {
            case "sin":
                return Math.sin(Math.toRadians(value));
            case "cos":
                return Math.cos(Math.toRadians(value));
            case "tan":
                return Math.tan(Math.toRadians(value));
            case "asin":
                if (value < -1 || value > 1) throw new Exception("数学错误");
                return Math.toDegrees(Math.asin(value));
            case "acos":
                if (value < -1 || value > 1) throw new Exception("数学错误");
                return Math.toDegrees(Math.acos(value));
            case "atan":
                return Math.toDegrees(Math.atan(value));
            case "ln":
                if (value <= 0) throw new Exception("数学错误");
                return Math.log(value);
            case "log":
                if (value <= 0) throw new Exception("数学错误");
                return Math.log10(value);
            case "sqrt":
                if (value < 0) throw new Exception("数学错误");
                return Math.sqrt(value);
            case "exp":
                return Math.exp(value);
            case "factorial":
                return factorial((int)value);
            default:
                throw new Exception("未知函数: " + func);
        }
    }
    
    /**
     * 计算阶乘
     */
    private static double factorial(int n) throws Exception {
        if (n < 0) throw new Exception("阶乘不支持负数");
        if (n > 20) throw new Exception("数值过大");
        if (n == 0 || n == 1) return 1;
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
    
    /**
     * 应用运算符
     */
    private static double applyOperator(String op, double a, double b) throws Exception {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "×":
                return a * b;
            case "÷":
                if (b == 0) {
                    throw new Exception("不能除以零");
                }
                return a / b;
            default:
                throw new Exception("未知运算符: " + op);
        }
    }
    
    /**
     * 格式化结果
     */
    private static String formatResult(double result) {
        // 检查是否为整数
        if (result == (long) result) {
            return String.valueOf((long) result);
        }
        
        // 科学计数法
        if (Math.abs(result) >= 1e9 || (Math.abs(result) < 1e-6 && result != 0)) {
            return String.format("%.6E", result);
        }
        
        // 普通小数
        String str = String.format("%.10f", result);
        // 移除尾部的0
        str = str.replaceAll("0+$", "").replaceAll("\\.$", "");
        return str;
    }
    
    /**
     * 判断是否为数字
     */
    private static boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 判断是否为运算符
     */
    private static boolean isOperator(String token) {
        return token.length() == 1 && OPERATORS.indexOf(token.charAt(0)) >= 0;
    }
    
    /**
     * 判断是否为函数
     */
    private static boolean isFunction(String token) {
        return FUNCTIONS.contains(token);
    }
    
    /**
     * 获取运算符优先级
     */
    private static int getPrecedence(String op) {
        switch (op) {
            case "+":
            case "-":
                return 1;
            case "×":
            case "÷":
                return 2;
            default:
                return 0;
        }
    }
}
