package com.pos.premium.ui.reports;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pos.premium.R;
import com.pos.premium.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class TopProductAdapter extends RecyclerView.Adapter<TopProductAdapter.ViewHolder> {

    private final List<ReportsViewModel.TopProduct> items = new ArrayList<>();

    public void setItems(List<ReportsViewModel.TopProduct> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_top_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView rankBadge;
        private final TextView productName;
        private final TextView productQuantity;
        private final TextView productRevenue;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            rankBadge = itemView.findViewById(R.id.rankBadge);
            productName = itemView.findViewById(R.id.productName);
            productQuantity = itemView.findViewById(R.id.productQuantity);
            productRevenue = itemView.findViewById(R.id.productRevenue);
        }

        void bind(ReportsViewModel.TopProduct product) {
            rankBadge.setText("#" + product.rank);
            productName.setText(product.name);
            productQuantity.setText(product.totalQty + " units sold");
            productRevenue.setText(FormatUtils.formatCurrency(product.totalRevenue));

            
            int badgeColor;
            switch (product.rank) {
                case 1:
                    badgeColor = itemView.getContext().getColor(R.color.secondary); 
                    break;
                case 2:
                    badgeColor = itemView.getContext().getColor(R.color.primary); 
                    break;
                case 3:
                    badgeColor = itemView.getContext().getColor(R.color.info); 
                    break;
                default:
                    badgeColor = itemView.getContext().getColor(R.color.bg_card_elevated);
                    break;
            }
            rankBadge.setBackgroundTintList(ColorStateList.valueOf(badgeColor));
        }
    }
}
