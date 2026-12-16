package com.pos.premium.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.pos.premium.R;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.utils.FormatUtils;

public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {

    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
    }

    private boolean showProfit = false;
    private OnTransactionClickListener clickListener;

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK = new DiffUtil.ItemCallback<Transaction>() {
        @Override public boolean areItemsTheSame(@NonNull Transaction o, @NonNull Transaction n) { return o.getId() == n.getId(); }
        @Override public boolean areContentsTheSame(@NonNull Transaction o, @NonNull Transaction n) { return o.getId() == n.getId() && o.getTotalAmount() == n.getTotalAmount(); }
    };

    public TransactionAdapter() { super(DIFF_CALLBACK); }
    public void setShowProfit(boolean showProfit) { this.showProfit = showProfit; notifyDataSetChanged(); }
    public void setOnTransactionClickListener(OnTransactionClickListener listener) { this.clickListener = listener; }

    @NonNull @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new TransactionViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction txn = getItem(position);
        holder.bind(txn, showProfit);
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onTransactionClick(txn);
        });
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        private final TextView txnIdText, detailsText, amountText, timeText;
        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            txnIdText = itemView.findViewById(R.id.txnId);
            detailsText = itemView.findViewById(R.id.txnDetails);
            amountText = itemView.findViewById(R.id.txnAmount);
            timeText = itemView.findViewById(R.id.txnTime);
        }
        void bind(Transaction txn, boolean showProfit) {
            txnIdText.setText(txn.getTransactionId() != null && !txn.getTransactionId().isEmpty() ? txn.getTransactionId() : "TXN-" + txn.getId());
            String details = (txn.getItemsSummary() != null ? txn.getItemsSummary() : "") + (txn.getPaymentMethod() != null ? " - " + txn.getPaymentMethod() : "");
            if (showProfit) details += " (Profit: " + FormatUtils.formatCurrency(txn.getProfitAmount()) + ")";
            detailsText.setText(details);
            amountText.setText(FormatUtils.formatCurrency(txn.getTotalAmount()));
            timeText.setText(FormatUtils.formatDateTime(txn.getCreatedAt()));
        }
    }
}