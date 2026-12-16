package com.pos.premium.ui.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.pos.premium.R;
import com.pos.premium.data.model.Product;
import com.pos.premium.utils.FormatUtils;

public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {

    private final OnProductClickListener listener;
    private boolean showProfitMargin = false; 

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onAddToCartClick(Product product);
    }

    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getPrice() == newItem.getPrice() &&
                   oldItem.getStock() == newItem.getStock() &&
                   oldItem.getExpiryDate() == newItem.getExpiryDate();
        }
    };

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setShowProfitMargin(boolean show) {
        this.showProfitMargin = show;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = getItem(position);
        holder.bind(product, listener, showProfitMargin);

        
        holder.itemView.setAnimation(
                AnimationUtils.loadAnimation(holder.itemView.getContext(), android.R.anim.fade_in));
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView categoryText;
        private final TextView priceText;
        private final View colorBar;
        private final ImageView addToCartBtn;
        private final TextView expiryBadge;
        private final TextView stockBadge;
        private final TextView profitMarginText;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.productName);
            categoryText = itemView.findViewById(R.id.productCategory);
            priceText = itemView.findViewById(R.id.productPrice);
            colorBar = itemView.findViewById(R.id.productColorBar);
            addToCartBtn = itemView.findViewById(R.id.addToCartBtn);
            expiryBadge = itemView.findViewById(R.id.expiryBadge);
            stockBadge = itemView.findViewById(R.id.stockBadge);
            profitMarginText = itemView.findViewById(R.id.profitMarginText);
        }

        void bind(Product product, OnProductClickListener listener, boolean showProfit) {
            nameText.setText(product.getName());

            
            String categoryLabel = product.getCategory();
            if (product.getDosageForm() != null && !product.getDosageForm().isEmpty()) {
                categoryLabel += " • " + product.getDosageForm();
            }
            if (product.getStrength() != null && !product.getStrength().isEmpty()) {
                categoryLabel += " " + product.getStrength();
            }
            categoryText.setText(categoryLabel);

            priceText.setText(product.getFormattedPrice());

            
            if (product.getExpiryDate() > 0) {
                expiryBadge.setVisibility(View.VISIBLE);
                if (product.isExpired()) {
                    expiryBadge.setText("⚠ EXPIRED");
                    expiryBadge.setTextColor(itemView.getContext().getColor(R.color.expiry_expired));
                    colorBar.setBackgroundColor(itemView.getContext().getColor(R.color.expiry_expired));
                } else if (product.isNearExpiry()) {
                    long daysLeft = (product.getExpiryDate() - System.currentTimeMillis()) / (24 * 60 * 60 * 1000);
                    expiryBadge.setText("⏰ " + daysLeft + "d left");
                    expiryBadge.setTextColor(itemView.getContext().getColor(R.color.expiry_near));
                    colorBar.setBackgroundColor(itemView.getContext().getColor(R.color.expiry_near));
                } else {
                    expiryBadge.setText("✓ Exp: " + FormatUtils.formatDate(product.getExpiryDate()));
                    expiryBadge.setTextColor(itemView.getContext().getColor(R.color.expiry_valid));
                    colorBar.setBackgroundResource(getCategoryColor(product.getCategory()));
                }
            } else {
                expiryBadge.setVisibility(View.GONE);
                colorBar.setBackgroundResource(getCategoryColor(product.getCategory()));
            }

            
            if (product.isOutOfStock()) {
                stockBadge.setVisibility(View.VISIBLE);
                stockBadge.setText("✗ Out of Stock");
                stockBadge.setTextColor(itemView.getContext().getColor(R.color.stock_out));
            } else if (product.isLowStock()) {
                stockBadge.setVisibility(View.VISIBLE);
                stockBadge.setText("▼ Low Stock: " + product.getStock());
                stockBadge.setTextColor(itemView.getContext().getColor(R.color.stock_low));
            } else {
                stockBadge.setVisibility(View.GONE);
            }

            
            if (showProfit && product.getPurchasePrice() > 0) {
                profitMarginText.setVisibility(View.VISIBLE);
                profitMarginText.setText(String.format("Margin: %.0f%% (Profit: %s)",
                        product.getProfitMarginPercent(), product.getFormattedUnitProfit()));
            } else {
                profitMarginText.setVisibility(View.GONE);
            }

            
            boolean canSell = product.isSellable();
            addToCartBtn.setAlpha(canSell ? 1.0f : 0.3f);
            addToCartBtn.setEnabled(canSell);
            if (product.isExpired()) {
                nameText.setAlpha(0.5f);
                priceText.setAlpha(0.5f);
            } else {
                nameText.setAlpha(1.0f);
                priceText.setAlpha(1.0f);
            }

            itemView.setOnClickListener(v -> listener.onProductClick(product));
            addToCartBtn.setOnClickListener(v -> {
                if (canSell) {
                    listener.onAddToCartClick(product);
                }
            });
        }

        private int getCategoryColor(String category) {
            if (category == null) return R.color.category_other;
            switch (category) {
                case "Analgesics": return R.color.category_analgesics;
                case "Antibiotics": return R.color.category_antibiotics;
                case "Vitamins": return R.color.category_vitamins;
                case "Cardiac": return R.color.category_cardiac;
                case "Diabetes": return R.color.category_diabetes;
                case "Gastro": return R.color.category_gastro;
                case "Respiratory": return R.color.category_respiratory;
                case "Topical": return R.color.category_topical;
                case "First Aid": return R.color.category_firstaid;
                default: return R.color.category_other;
            }
        }
    }
}
