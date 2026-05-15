package com.example.expensetracker;

import android.graphics.Color;
import android.view.*;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.R;
import com.example.expensetracker.TransactionModel;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    List<TransactionModel> list;

    public TransactionAdapter(List<TransactionModel> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView category, amount, date, tvType;

        public ViewHolder(View itemView) {
            super(itemView);
            category = itemView.findViewById(R.id.tvCategory);
            amount = itemView.findViewById(R.id.tvAmount);
            date = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.transaction_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        TransactionModel t = list.get(position);
        holder.category.setText(t.category);
        holder.amount.setText("₹" + t.amount);
        holder.date.setText(t.date);
        String type = list.get(position).type;

        holder.tvType.setText(type);

        if (type.equalsIgnoreCase("income")) {
            holder.tvType.setTextColor(Color.parseColor("#00C853")); // green
        } else {
            holder.tvType.setTextColor(Color.parseColor("#D50000")); // red
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
