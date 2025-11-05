package com.example.myapplication;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * 计算引擎单元测试
 */
public class ExampleUnitTest {
    
    @Test
    public void testBasicAddition() throws Exception {
        assertEquals("4", ExpressionEvaluator.evaluate("2+2"));
    }
    
    @Test
    public void testBasicSubtraction() throws Exception {
        assertEquals("3", ExpressionEvaluator.evaluate("5-2"));
    }
    
    @Test
    public void testBasicMultiplication() throws Exception {
        assertEquals("6", ExpressionEvaluator.evaluate("2×3"));
    }
    
    @Test
    public void testBasicDivision() throws Exception {
        assertEquals("2", ExpressionEvaluator.evaluate("6÷3"));
    }
    
    @Test
    public void testComplexExpression() throws Exception {
        assertEquals("14", ExpressionEvaluator.evaluate("2+3×4"));
    }
    
    @Test
    public void testBrackets() throws Exception {
        assertEquals("20", ExpressionEvaluator.evaluate("(2+3)×4"));
    }
    
    @Test
    public void testDecimalNumbers() throws Exception {
        String result = ExpressionEvaluator.evaluate("2.5+2.5");
        assertEquals("5", result);
    }
    
    @Test
    public void testPercentage() throws Exception {
        String result = ExpressionEvaluator.evaluate("50%");
        assertEquals("0.5", result);
    }
    
    @Test
    public void testSinFunction() throws Exception {
        String result = ExpressionEvaluator.evaluate("sin(30)");
        // sin(30°) = 0.5
        assertTrue(Double.parseDouble(result) > 0.49 && Double.parseDouble(result) < 0.51);
    }
    
    @Test
    public void testCosFunction() throws Exception {
        String result = ExpressionEvaluator.evaluate("cos(0)");
        assertEquals("1", result);
    }
    
    @Test
    public void testSqrtFunction() throws Exception {
        assertEquals("3", ExpressionEvaluator.evaluate("sqrt(9)"));
    }
    
    @Test
    public void testLnFunction() throws Exception {
        String result = ExpressionEvaluator.evaluate("ln(2.718281828)");
        // ln(e) ≈ 1
        assertTrue(Double.parseDouble(result) > 0.99 && Double.parseDouble(result) < 1.01);
    }
    
    @Test
    public void testLogFunction() throws Exception {
        assertEquals("2", ExpressionEvaluator.evaluate("log(100)"));
    }
    
    @Test(expected = Exception.class)
    public void testDivisionByZero() throws Exception {
        ExpressionEvaluator.evaluate("5÷0");
    }
    
    @Test(expected = Exception.class)
    public void testNegativeSqrt() throws Exception {
        ExpressionEvaluator.evaluate("sqrt(-1)");
    }
    
    @Test(expected = Exception.class)
    public void testInvalidExpression() throws Exception {
        ExpressionEvaluator.evaluate("2++3");
    }
}