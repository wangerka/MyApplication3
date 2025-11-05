package com.freeme.calculator;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * 表达式计算引擎
 * 支持基础四则运算和科学计算函数
 */
public class ExpressionEvaluator {
    
    /**
     * 计算表达式结果
     * @param expression 表达式字符串
     * @param context Context对象
     * @return 计算结果
     * @throws Exception 计算异常
     */
    public static String evaluate(String expression, Context context) throws Exception {
        if (expression == null || expression.trim().isEmpty()) {
            return context.getString(R.string.default_display);
        }
        
        expression = expression.trim();
        expression = normalizeExpression(expression, context);
        
        // 验证表达式
        validateExpression(expression, context);
        
        // 解析并计算
        double result = evaluateExpression(expression, context);
        
        // 格式化结果
        return formatResult(result, context);
    }
    
    /**
     * 标准化表达式
     */
    private static String normalizeExpression(String expr, Context context) {
        // 替换百分号为除以100
        expr = expr.replace(context.getString(R.string.percent_symbol), context.getString(R.string.percent_replace));
        // 替换π
        expr = expr.replace(context.getString(R.string.pi_symbol), String.valueOf(Math.PI));
        // 替换e
        expr = expr.replace(context.getString(R.string.e_symbol), String.valueOf(Math.E));
        return expr;
    }
    
    /**
     * 验证表达式合法性
     */
    private static void validateExpression(String expr, Context context) throws Exception {
        String operators = context.getString(R.string.operators);
        // 检查括号匹配
        int brackets = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') brackets++;
            if (c == ')') brackets--;
            if (brackets < 0) {
                throw new Exception(context.getString(R.string.error_brackets_mismatch));
            }
        }
        if (brackets != 0) {
            throw new Exception(context.getString(R.string.error_brackets_mismatch));
        }
        
        // 检查是否以运算符结尾
        if (expr.length() > 0) {
            char last = expr.charAt(expr.length() - 1);
            if (operators.indexOf(last) >= 0) {
                throw new Exception(context.getString(R.string.error_expression_format));
            }
        }
    }
    
    /**
     * 计算表达式
     */
    private static double evaluateExpression(String expr, Context context) throws Exception {
        List<String> tokens = tokenize(expr, context);
        List<String> postfix = infixToPostfix(tokens, context);
        return evaluatePostfix(postfix, context);
    }
    
    /**
     * 词法分析：将表达式分解为token
     */
    private static List<String> tokenize(String expr, Context context) throws Exception {
        String operators = context.getString(R.string.operators);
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
                } else if (operators.indexOf(c) >= 0) {
                    // 处理负号
                    if (c == '-' && (tokens.isEmpty() || 
                        tokens.get(tokens.size() - 1).equals("(") ||
                        isOperator(tokens.get(tokens.size() - 1), context))) {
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
    private static List<String> infixToPostfix(List<String> tokens, Context context) throws Exception {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();
        
        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if (isFunction(token, context)) {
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
                if (!operators.isEmpty() && isFunction(operators.peek(), context)) {
                    output.add(operators.pop());
                }
            } else if (isOperator(token, context)) {
                while (!operators.isEmpty() && 
                       !operators.peek().equals("(") &&
                       getPrecedence(operators.peek(), context) >= getPrecedence(token, context)) {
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
    private static double evaluatePostfix(List<String> postfix, Context context) throws Exception {
        Stack<Double> stack = new Stack<>();
        
        for (String token : postfix) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (isFunction(token, context)) {
                if (stack.isEmpty()) {
                    throw new Exception(context.getString(R.string.error_expression_invalid));
                }
                double value = stack.pop();
                stack.push(applyFunction(token, value, context));
            } else if (isOperator(token, context)) {
                if (stack.size() < 2) {
                    throw new Exception(context.getString(R.string.error_expression_invalid));
                }
                double b = stack.pop();
                double a = stack.pop();
                stack.push(applyOperator(token, a, b, context));
            }
        }
        
        if (stack.size() != 1) {
            throw new Exception(context.getString(R.string.error_expression_invalid));
        }
        
        return stack.pop();
    }
    
    /**
     * 应用函数
     */
    private static double applyFunction(String func, double value, Context context) throws Exception {
        switch (func) {
            case "sin":
                return Math.sin(Math.toRadians(value));
            case "cos":
                return Math.cos(Math.toRadians(value));
            case "tan":
                return Math.tan(Math.toRadians(value));
            case "asin":
                if (value < -1 || value > 1) throw new Exception(context.getString(R.string.error_math));
                return Math.toDegrees(Math.asin(value));
            case "acos":
                if (value < -1 || value > 1) throw new Exception(context.getString(R.string.error_math));
                return Math.toDegrees(Math.acos(value));
            case "atan":
                return Math.toDegrees(Math.atan(value));
            case "ln":
                if (value <= 0) throw new Exception(context.getString(R.string.error_math));
                return Math.log(value);
            case "log":
                if (value <= 0) throw new Exception(context.getString(R.string.error_math));
                return Math.log10(value);
            case "sqrt":
                if (value < 0) throw new Exception(context.getString(R.string.error_math));
                return Math.sqrt(value);
            case "exp":
                return Math.exp(value);
            case "factorial":
                return factorial((int)value, context);
            default:
                throw new Exception(context.getString(R.string.error_unknown_function, func));
        }
    }
    
    /**
     * 计算阶乘
     */
    private static double factorial(int n, Context context) throws Exception {
        if (n < 0) throw new Exception(context.getString(R.string.error_factorial_negative));
        if (n > 20) throw new Exception(context.getString(R.string.error_factorial_too_large));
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
    private static double applyOperator(String op, double a, double b, Context context) throws Exception {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "×":
                return a * b;
            case "÷":
                if (b == 0) {
                    throw new Exception(context.getString(R.string.error_divide_by_zero));
                }
                return a / b;
            default:
                throw new Exception(context.getString(R.string.error_unknown_operator, op));
        }
    }
    
    /**
     * 格式化结果
     */
    private static String formatResult(double result, Context context) {
        // 检查是否为整数
        if (result == (long) result) {
            return String.valueOf((long) result);
        }
        
        // 科学计数法
        if (Math.abs(result) >= 1e9 || (Math.abs(result) < 1e-6 && result != 0)) {
            return String.format(context.getString(R.string.scientific_format), result);
        }
        
        // 普通小数
        String str = String.format(context.getString(R.string.decimal_format), result);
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
    private static boolean isOperator(String token, Context context) {
        String operators = context.getString(R.string.operators);
        return token.length() == 1 && operators.indexOf(token.charAt(0)) >= 0;
    }
    
    /**
     * 判断是否为函数
     */
    private static boolean isFunction(String token, Context context) {
        String functions = context.getString(R.string.functions);
        return functions.contains(token);
    }
    
    /**
     * 获取运算符优先级
     */
    private static int getPrecedence(String op, Context context) {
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
