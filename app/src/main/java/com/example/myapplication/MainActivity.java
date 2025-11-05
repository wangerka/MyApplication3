<<<<<<< Local
package com.example.myapplication;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.myapplication.R;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 计算器主活动
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvExpression;
    private TextView tvResult;
    private StringBuilder currentExpression;
    private String lastResult;
    private boolean isNewCalculation;
    private HistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        
        currentExpression = new StringBuilder();
        lastResult = "";
        isNewCalculation = true;
        historyManager = new HistoryManager(this);
        
        // 恢复状态
        if (savedInstanceState != null) {
            currentExpression = new StringBuilder(savedInstanceState.getString("expression", ""));
            lastResult = savedInstanceState.getString("lastResult", "");
            isNewCalculation = savedInstanceState.getBoolean("isNewCalculation", true);
            updateDisplay();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("expression", currentExpression.toString());
        outState.putString("lastResult", lastResult);
        outState.putBoolean("isNewCalculation", isNewCalculation);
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
        if (viewId == R.id.btnDelete) {
            handleDelete();
        } else if (viewId == R.id.btnSin) {
            handleFunction("sin(");
        } else if (viewId == R.id.btnCos) {
            handleFunction("cos(");
        } else if (viewId == R.id.btnTan) {
            handleFunction("tan(");
        } else if (viewId == R.id.btnLn) {
            handleFunction("ln(");
        } else if (viewId == R.id.btnLog) {
            handleFunction("log(");
        } else if (viewId == R.id.btnSqrt) {
            handleFunction("sqrt(");
        } else if (viewId == R.id.btnPi) {
            handleConstant("π");
        } else if (viewId == R.id.btnE) {
            handleConstant("e");
        } else if (viewId == R.id.btnLeftBracket) {
            handleBracket("(");
        } else if (viewId == R.id.btnRightBracket) {
            handleBracket(")");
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
            currentExpression = new StringBuilder("0.");
            isNewCalculation = false;
        } else {
            String expr = currentExpression.toString();
            int lastOperatorIndex = Math.max(
                Math.max(expr.lastIndexOf('+'), expr.lastIndexOf('-')),
                Math.max(expr.lastIndexOf('×'), expr.lastIndexOf('÷'))
            );
            String currentNumber = expr.substring(lastOperatorIndex + 1);
            
            if (!currentNumber.contains(".")) {
                if (currentNumber.isEmpty()) {
                    currentExpression.append("0.");
                } else {
                    currentExpression.append(".");
                }
            }
        }
        updateDisplay();
    }

    private void handleClear() {
        currentExpression = new StringBuilder();
        lastResult = "";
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
                Toast.makeText(this, "请先输入数字", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handlePercent() {
        currentExpression.append("%");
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
        if (isNewCalculation && bracket.equals("(")) {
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
            String result = ExpressionEvaluator.evaluate(expression);
            
            tvExpression.setText(expression);
            tvResult.setText(result);
            
            lastResult = result;
            isNewCalculation = true;
            
            // 保存到历史记录
            historyManager.addHistory(expression, result);
        } catch (Exception e) {
            tvResult.setText("错误");
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateDisplay() {
        String expr = currentExpression.toString();
        if (expr.isEmpty()) {
            tvExpression.setText("");
            tvResult.setText("0");
        } else {
            tvExpression.setText(expr);
            try {
                String preview = ExpressionEvaluator.evaluate(expr);
                tvResult.setText(preview);
            } catch (Exception e) {
                if (lastResult.isEmpty()) {
                    tvResult.setText("0");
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
        
        final HistoryAdapter adapter = new HistoryAdapter(this, historyManager.getHistory());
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
                Toast.makeText(MainActivity.this, "已复用结果", Toast.LENGTH_SHORT).show();
            }
        });
        
        // 清空历史
        btnClearHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                historyManager.clearHistory();
                adapter.updateData(historyManager.getHistory());
                listViewHistory.setVisibility(View.GONE);
                tvEmptyHistory.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "已清空历史记录", Toast.LENGTH_SHORT).show();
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
            window.setLayout((int)(getResources().getDisplayMetrics().widthPixels * 0.9), 
                           (int)(getResources().getDisplayMetrics().heightPixels * 0.7));
        }
    }

    private boolean isOperatorChar(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }
}
=======
package com.example.myapplication;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.myapplication.R;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 计算器主活动
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvExpression;
    private TextView tvResult;
    private StringBuilder currentExpression;
    private String lastResult;
    private boolean isNewCalculation;
    private HistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        
        currentExpression = new StringBuilder();
        lastResult = "";
        isNewCalculation = true;
        historyManager = new HistoryManager(this);
        
        // 恢复状态
        if (savedInstanceState != null) {
            currentExpression = new StringBuilder(savedInstanceState.getString("expression", ""));
            lastResult = savedInstanceState.getString("lastResult", "");
            isNewCalculation = savedInstanceState.getBoolean("isNewCalculation", true);
            updateDisplay();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("expression", currentExpression.toString());
        outState.putString("lastResult", lastResult);
        outState.putBoolean("isNewCalculation", isNewCalculation);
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
        } else if (viewId == R.id.btnAdvanced) {
            handleAdvanced();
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
        if (viewId == R.id.btnDelete) {
            handleDelete();
        } else if (viewId == R.id.btnSin) {
            handleFunction("sin(");
        } else if (viewId == R.id.btnCos) {
            handleFunction("cos(");
        } else if (viewId == R.id.btnTan) {
            handleFunction("tan(");
        } else if (viewId == R.id.btnLn) {
            handleFunction("ln(");
        } else if (viewId == R.id.btnLog) {
            handleFunction("log(");
        } else if (viewId == R.id.btnSqrt) {
            handleFunction("sqrt(");
        } else if (viewId == R.id.btnPi) {
            handleConstant("π");
        } else if (viewId == R.id.btnE) {
            handleConstant("e");
        } else if (viewId == R.id.btnLeftBracket) {
            handleBracket("(");
        } else if (viewId == R.id.btnRightBracket) {
            handleBracket(")");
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
            currentExpression = new StringBuilder("0.");
            isNewCalculation = false;
        } else {
            String expr = currentExpression.toString();
            int lastOperatorIndex = Math.max(
                Math.max(expr.lastIndexOf('+'), expr.lastIndexOf('-')),
                Math.max(expr.lastIndexOf('×'), expr.lastIndexOf('÷'))
            );
            String currentNumber = expr.substring(lastOperatorIndex + 1);
            
            if (!currentNumber.contains(".")) {
                if (currentNumber.isEmpty()) {
                    currentExpression.append("0.");
                } else {
                    currentExpression.append(".");
                }
            }
        }
        updateDisplay();
    }

    private void handleClear() {
        currentExpression = new StringBuilder();
        lastResult = "";
        isNewCalculation = true;
        updateDisplay();
    }

    private void handleDelete() {
        if (currentExpression.length() > 0) {
            currentExpression.deleteCharAt(currentExpression.length() - 1);
            updateDisplay();
        }
    }

    private void handleAdvanced() {
        Intent intent = new Intent(this, AdvancedCalculatorActivity.class);
        startActivity(intent);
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
                Toast.makeText(this, "请先输入数字", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handlePercent() {
        currentExpression.append("%");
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
        if (isNewCalculation && bracket.equals("(")) {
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
            String result = ExpressionEvaluator.evaluate(expression);
            
            tvExpression.setText(expression);
            tvResult.setText(result);
            
            lastResult = result;
            isNewCalculation = true;
            
            // 保存到历史记录（简单计算器类型）
            historyManager.addHistory(expression, result, "simple");
        } catch (Exception e) {
            tvResult.setText("错误");
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateDisplay() {
        String expr = currentExpression.toString();
        if (expr.isEmpty()) {
            tvExpression.setText("");
            tvResult.setText("0");
        } else {
            tvExpression.setText(expr);
            try {
                String preview = ExpressionEvaluator.evaluate(expr);
                tvResult.setText(preview);
            } catch (Exception e) {
                if (lastResult.isEmpty()) {
                    tvResult.setText("0");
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
        
        final HistoryAdapter adapter = new HistoryAdapter(this, historyManager.getHistory("simple"));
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
                Toast.makeText(MainActivity.this, "已复用结果", Toast.LENGTH_SHORT).show();
            }
        });
        
        // 清空历史
        btnClearHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                historyManager.clearHistory("simple");
                adapter.updateData(historyManager.getHistory("simple"));
                listViewHistory.setVisibility(View.GONE);
                tvEmptyHistory.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "已清空历史记录", Toast.LENGTH_SHORT).show();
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
            window.setLayout((int)(getResources().getDisplayMetrics().widthPixels * 0.9), 
                           (int)(getResources().getDisplayMetrics().heightPixels * 0.7));
        }
    }

    private boolean isOperatorChar(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷';
    }
}
>>>>>>> Remote
