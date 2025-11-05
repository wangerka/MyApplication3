package com.example.myapplication;

/**
 * 历史记录数据模型
 */
public class CalculationHistory {
    private String expression;
    private String result;
    private long timestamp;
    private String calculatorType; // "simple" or "advanced"

    public CalculationHistory(String expression, String result, long timestamp) {
        this.expression = expression;
        this.result = result;
        this.timestamp = timestamp;
        this.calculatorType = "simple"; // 默认为简单计算器
    }

    public CalculationHistory(String expression, String result, long timestamp, String calculatorType) {
        this.expression = expression;
        this.result = result;
        this.timestamp = timestamp;
        this.calculatorType = calculatorType;
    }

    public String getExpression() {
        return expression;
    }

    public String getResult() {
        return result;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getCalculatorType() {
        return calculatorType;
    }

    public void setCalculatorType(String calculatorType) {
        this.calculatorType = calculatorType;
    }

    public String getFormattedTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }

    @Override
    public String toString() {
        return expression + " = " + result;
    }
}
