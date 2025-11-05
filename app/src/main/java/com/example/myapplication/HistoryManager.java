package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/**
 * 历史记录管理器
 * 使用SharedPreferences存储历史记录
 */
public class HistoryManager {
    private static final String PREFS_NAME = "CalculatorHistory";
    private static final String KEY_HISTORY = "history";
    private static final int MAX_HISTORY_SIZE = 100;

    private SharedPreferences prefs;
    private List<CalculationHistory> historyList;

    public HistoryManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        historyList = new ArrayList<>();
        loadHistory();
    }

    /**
     * 添加历史记录
     */
    public void addHistory(String expression, String result) {
        addHistory(expression, result, "simple");
    }

    /**
     * 添加历史记录（指定类型）
     */
    public void addHistory(String expression, String result, String calculatorType) {
        CalculationHistory history = new CalculationHistory(expression, result, System.currentTimeMillis(), calculatorType);
        historyList.add(0, history); // 添加到列表开头
        
        // 限制历史记录数量
        if (historyList.size() > MAX_HISTORY_SIZE) {
            historyList.remove(historyList.size() - 1);
        }
        
        saveHistory();
    }

    /**
     * 获取所有历史记录
     */
    public List<CalculationHistory> getHistory() {
        return new ArrayList<>(historyList);
    }

    /**
     * 根据类型获取历史记录
     */
    public List<CalculationHistory> getHistory(String calculatorType) {
        List<CalculationHistory> filteredList = new ArrayList<>();
        for (CalculationHistory history : historyList) {
            if (calculatorType.equals(history.getCalculatorType())) {
                filteredList.add(history);
            }
        }
        return filteredList;
    }

    /**
     * 清空历史记录
     */
    public void clearHistory() {
        historyList.clear();
        saveHistory();
    }

    /**
     * 清空指定类型的历史记录
     */
    public void clearHistory(String calculatorType) {
        historyList.removeIf(history -> calculatorType.equals(history.getCalculatorType()));
        saveHistory();
    }

    /**
     * 删除指定位置的历史记录
     */
    public void deleteHistory(int position) {
        if (position >= 0 && position < historyList.size()) {
            historyList.remove(position);
            saveHistory();
        }
    }

    /**
     * 保存历史记录到SharedPreferences
     */
    private void saveHistory() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (CalculationHistory history : historyList) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("expression", history.getExpression());
                jsonObject.put("result", history.getResult());
                jsonObject.put("timestamp", history.getTimestamp());
                jsonObject.put("calculatorType", history.getCalculatorType());
                jsonArray.put(jsonObject);
            }
            
            prefs.edit().putString(KEY_HISTORY, jsonArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * 从SharedPreferences加载历史记录
     */
    private void loadHistory() {
        String historyJson = prefs.getString(KEY_HISTORY, "[]");
        try {
            JSONArray jsonArray = new JSONArray(historyJson);
            historyList.clear();
            
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String expression = jsonObject.getString("expression");
                String result = jsonObject.getString("result");
                long timestamp = jsonObject.getLong("timestamp");
                String calculatorType = jsonObject.optString("calculatorType", "simple");
                historyList.add(new CalculationHistory(expression, result, timestamp, calculatorType));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
