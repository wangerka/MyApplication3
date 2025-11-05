package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

/**
 * 历史记录列表适配器
 */
public class HistoryAdapter extends BaseAdapter {
    private Context context;
    private List<CalculationHistory> historyList;

    public HistoryAdapter(Context context, List<CalculationHistory> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @Override
    public int getCount() {
        return historyList.size();
    }

    @Override
    public Object getItem(int position) {
        return historyList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
            holder = new ViewHolder();
            holder.tvTime = convertView.findViewById(R.id.tvTime);
            holder.tvExpression = convertView.findViewById(R.id.tvExpression);
            holder.tvResult = convertView.findViewById(R.id.tvResult);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        CalculationHistory history = historyList.get(position);
        holder.tvTime.setText(history.getFormattedTime());
        holder.tvExpression.setText(history.getExpression());
        holder.tvResult.setText("= " + history.getResult());

        return convertView;
    }

    static class ViewHolder {
        TextView tvTime;
        TextView tvExpression;
        TextView tvResult;
    }

    public void updateData(List<CalculationHistory> newList) {
        this.historyList = newList;
        notifyDataSetChanged();
    }
}
