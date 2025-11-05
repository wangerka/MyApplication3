package com.freeme.calculator;

import android.app.Dialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 高级计算器活动
 */
public class AdvancedCalculatorActivity extends AppCompatActivity {

    private TextView tvExpression;
    private TextView tvResult;
    private StringBuilder currentExpression;
    private String lastResult;
    private boolean isNewCalculation;
    private HistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advanced_calculator);

        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_advanced_calculator);
        }

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        
        currentExpression = new StringBuilder();
        lastResult = getString(R.string.empty_string);
        isNewCalculation = true;
        historyManager = new HistoryManager(this);
        
        // 恢复状态
        if (savedInstanceState != null) {
            currentExpression = new StringBuilder(savedInstanceState.getString(getString(R.string.key_expression), getString(R.string.empty_string)));
            lastResult = savedInstanceState.getString(getString(R.string.key_last_result), getString(R.string.empty_string));
            isNewCalculation = savedInstanceState.getBoolean(getString(R.string.key_is_new_calculation), true);
            updateDisplay();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(getString(R.string.key_expression), currentExpression.toString());
        outState.putString(getString(R.string.key_last_result), lastResult);
        outState.putBoolean(getString(R.string.key_is_new_calculation), isNewCalculation);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * 按钮点击事件处理
     */
    public void onButtonClick(View view) {
        Button button = (Button) view;
        String buttonText = button.getText().toString();

        int viewId = view.getId();
        if (viewId == R.id.btnClear) {
            handleClear();
        } else if (viewId == R.id.btnDelete) {
            handleDelete();
        } else if (viewId == R.id.btnToggleSign) {
            handleToggleSign();
        } else if (viewId == R.id.btnPercent) {
            handlePercent();
        } else if (viewId == R.id.btnEquals) {
            handleEquals();
        } else if (viewId == R.id.btnDivide || viewId == R.id.btnMultiply || 
                   viewId == R.id.btnMinus || viewId == R.id.btnPlus) {
            handleOperator(buttonText);
        } else if (viewId == R.id.btnDot) {
            handleDot();
        } else {
            handleNumber(buttonText);
        }
    }

    /**
     * 科学计算按钮点击事件处理
     */
    public void onScientificButtonClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.btnSin) {
            handleFunction(getString(R.string.func_sin));
        } else if (viewId == R.id.btnCos) {
            handleFunction(getString(R.string.func_cos));
        } else if (viewId == R.id.btnTan) {
            handleFunction(getString(R.string.func_tan));
        } else if (viewId == R.id.btnLn) {
            handleFunction(getString(R.string.func_ln));
        } else if (viewId == R.id.btnLog) {
            handleFunction(getString(R.string.func_log));
        } else if (viewId == R.id.btnSqrt) {
            handleFunction(getString(R.string.func_sqrt));
        } else if (viewId == R.id.btnPi) {
            handleConstant(getString(R.string.pi_symbol));
        } else if (viewId == R.id.btnE) {
            handleConstant(getString(R.string.e_symbol));
        } else if (viewId == R.id.btnLeftBracket) {
            handleBracket(getString(R.string.left_bracket));
        } else if (viewId == R.id.btnRightBracket) {
            handleBracket(getString(R.string.right_bracket));
        }
    }

    private void handleNumber(String number) {
        if (isNewCalculation) {
            currentExpression = new StringBuilder();
            isNewCalculation = false;
        }
        currentExpression.append(number);
        updateDisplay();
    }

    private void handleOperator(String operator) {
        if (currentExpression.length() == 0 && !lastResult.isEmpty()) {
            currentExpression.append(lastResult);
        }
        
        if (currentExpression.length() > 0) {
            char lastChar = currentExpression.charAt(currentExpression.length() - 1);
            if (isOperatorChar(lastChar)) {
                currentExpression.setCharAt(currentExpression.length() - 1, operator.charAt(0));
            } else {
                currentExpression.append(operator);
            }
            isNewCalculation = false;
            updateDisplay();
        }
    }

    private void handleDot() {
        if (isNewCalculation) {
            currentExpression = new StringBuilder(getString(R.string.zero_dot));
            isNewCalculation = false;
        } else {
            String expr = currentExpression.toString();
            int lastOperatorIndex = Math.max(
                Math.max(expr.lastIndexOf('+'), expr.lastIndexOf('-')),
                Math.max(expr.lastIndexOf('×'), expr.lastIndexOf('÷'))
            );
            String currentNumber = expr.substring(lastOperatorIndex + 1);
            
            if (!currentNumber.contains(getString(R.string.decimal_dot))) {
                if (currentNumber.isEmpty()) {
                    currentExpression.append(getString(R.string.zero_dot));
                } else {
                    currentExpression.append(getString(R.string.decimal_dot));
                }
            }
        }
        updateDisplay();
    }

    private void handleClear() {
        currentExpression = new StringBuilder();
        lastResult = getString(R.string.empty_string);
        isNewCalculation = true;
        updateDisplay();
    }

    private void handleDelete() {
        if (currentExpression.length() > 0) {
            currentExpression.deleteCharAt(currentExpression.length() - 1);
            updateDisplay();
        }
    }

    private void handleToggleSign() {
        String expr = currentExpression.toString();
        if (expr.isEmpty() && !lastResult.isEmpty()) {
            try {
                double value = Double.parseDouble(lastResult);
                currentExpression = new StringBuilder(String.valueOf(-value));
                isNewCalculation = false;
                updateDisplay();
            } catch (Exception e) {
                // 忽略错误
            }
        } else if (!expr.isEmpty()) {
            try {
                double value = Double.parseDouble(expr);
                currentExpression = new StringBuilder(String.valueOf(-value));
                updateDisplay();
            } catch (Exception e) {
                Toast.makeText(this, R.string.toast_enter_number_first, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handlePercent() {
        currentExpression.append(getString(R.string.percent_symbol));
        updateDisplay();
    }

    private void handleFunction(String function) {
        if (isNewCalculation) {
            currentExpression = new StringBuilder();
            isNewCalculation = false;
        }
        currentExpression.append(function);
        updateDisplay();
    }

    private void handleConstant(String constant) {
        if (isNewCalculation) {
            currentExpression = new StringBuilder();
            isNewCalculation = false;
        }
        currentExpression.append(constant);
        updateDisplay();
    }

    private void handleBracket(String bracket) {
        if (isNewCalculation && bracket.equals(getString(R.string.left_bracket))) {
            currentExpression = new StringBuilder();
            isNewCalculation = false;
        }
        currentExpression.append(bracket);
        updateDisplay();
    }

    private void handleEquals() {
        if (currentExpression.length() == 0) {
            return;
        }

        try {
            String expression = currentExpression.toString();
            String result = ExpressionEvaluator.evaluate(expression, this);
            
            tvExpression.setText(expression);
            tvResult.setText(result);
            
            lastResult = result;
            isNewCalculation = true;
            
            // 保存到历史记录（高级计算器类型）
            historyManager.addHistory(expression, result, getString(R.string.calculator_type_advanced));
        } catch (Exception e) {
            tvResult.setText(R.string.error_text);
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateDisplay() {
        String expr = currentExpression.toString();
        if (expr.isEmpty()) {
            tvExpression.setText(R.string.empty_string);
            tvResult.setText(R.string.default_display);
        } else {
            tvExpression.setText(expr);
            try {
                String preview = ExpressionEvaluator.evaluate(expr, this);
                tvResult.setText(preview);
            } catch (Exception e) {
                if (lastResult.isEmpty()) {
                    tvResult.setText(R.string.default_display);
                } else {
                    tvResult.setText(lastResult);
                }
            }
        }
    }

    /**
     * 历史记录按钮点击
     */
    public void onHistoryClick(View view) {
        showHistoryDialog();
    }

    /**
     * 显示历史记录对话框
     */
    private void showHistoryDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_history);
        
        ListView listViewHistory = dialog.findViewById(R.id.listViewHistory);
        TextView tvEmptyHistory = dialog.findViewById(R.id.tvEmptyHistory);
        Button btnClearHistory = dialog.findViewById(R.id.btnClearHistory);
        Button btnCloseHistory = dialog.findViewById(R.id.btnCloseHistory);
        
        final HistoryAdapter adapter = new HistoryAdapter(this, historyManager.getHistory(getString(R.string.calculator_type_advanced)));
        listViewHistory.setAdapter(adapter);
        
        // 显示/隐藏空状态
        if (adapter.getCount() == 0) {
            listViewHistory.setVisibility(View.GONE);
            tvEmptyHistory.setVisibility(View.VISIBLE);
        } else {
            listViewHistory.setVisibility(View.VISIBLE);
            tvEmptyHistory.setVisibility(View.GONE);
        }
        
        // 点击历史记录项
        listViewHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                CalculationHistory history = (CalculationHistory) adapter.getItem(position);
                currentExpression = new StringBuilder(history.getResult());
                isNewCalculation = false;
                updateDisplay();
                dialog.dismiss();
                Toast.makeText(AdvancedCalculatorActivity.this, R.string.toast_result_reused, Toast.LENGTH_SHORT).show();
            }
        });
        
        // 清空历史
        btnClearHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                historyManager.clearHistory(getString(R.string.calculator_type_advanced));
                adapter.updateData(historyManager.getHistory(getString(R.string.calculator_type_advanced)));
                listViewHistory.setVisibility(View.GONE);
                tvEmptyHistory.setVisibility(View.VISIBLE);
                Toast.makeText(AdvancedCalculatorActivity.this, R.string.toast_history_cleared, Toast.LENGTH_SHORT).show();
            }
        });
        
        // 关闭对话框
        btnCloseHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            float widthRatio = Float.parseFloat(getString(R.string.dialog_width_ratio));
            float heightRatio = Float.parseFloat(getString(R.string.dialog_height_ratio));
            window.setLayout((int)(getResources().getDisplayMetrics().widthPixels * widthRatio), 
                           (int)(getResources().getDisplayMetrics().heightPixels * heightRatio));
        }
    }

    private boolean isOperatorChar(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }
}
