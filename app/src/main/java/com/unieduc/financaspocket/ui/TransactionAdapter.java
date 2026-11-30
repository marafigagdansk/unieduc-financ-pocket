package com.unieduc.financaspocket.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.unieduc.financaspocket.R;
import com.unieduc.financaspocket.model.Transaction;
import com.unieduc.financaspocket.util.FinanceUtils;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnTransactionActionListener {
        void onItemClick(Transaction transaction);
        void onDeleteClick(Transaction transaction);
    }

    private final List<Transaction> items = new ArrayList<>();
    private final OnTransactionActionListener listener;

    public TransactionAdapter(OnTransactionActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Transaction> transactions) {
        items.clear();
        if (transactions != null) {
            items.addAll(transactions);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction tx = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvDescription.setText(tx.getDescription());
        holder.tvCategory.setText(tx.getCategory() != null ? tx.getCategory() : "Outros");
        holder.tvDate.setText(FinanceUtils.formatIsoToBrDate(tx.getDate()));

        if (tx.isIncome()) {
            holder.iconContainer.setBackgroundResource(R.drawable.bg_icon_income);
            holder.ivTypeIcon.setImageResource(R.drawable.ic_arrow_down);
            holder.tvAmount.setText("+ " + FinanceUtils.formatCurrency(tx.getAmount()));
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.primary));
        } else {
            holder.iconContainer.setBackgroundResource(R.drawable.bg_icon_expense);
            holder.ivTypeIcon.setImageResource(R.drawable.ic_arrow_up);
            holder.tvAmount.setText("- " + FinanceUtils.formatCurrency(tx.getAmount()));
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.tertiary));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(tx);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(tx);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout iconContainer;
        final ImageView ivTypeIcon;
        final TextView tvDescription;
        final TextView tvCategory;
        final TextView tvDate;
        final TextView tvAmount;
        final ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            iconContainer = itemView.findViewById(R.id.iconContainer);
            ivTypeIcon = itemView.findViewById(R.id.ivTypeIcon);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
