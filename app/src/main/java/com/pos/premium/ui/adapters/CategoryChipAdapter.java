package com.pos.premium.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pos.premium.R;

import java.util.ArrayList;
import java.util.List;

public class CategoryChipAdapter extends RecyclerView.Adapter<CategoryChipAdapter.ChipViewHolder> {

    private List<String> categories = new ArrayList<>();
    private int selectedPosition = 0;
    private final OnCategorySelectedListener listener;

    public interface OnCategorySelectedListener {
        void onCategorySelected(String category);
    }

    public CategoryChipAdapter(OnCategorySelectedListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_chip, parent, false);
        return new ChipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChipViewHolder holder, int position) {
        String category = categories.get(position);
        holder.chipText.setText(category);
        holder.chipText.setSelected(position == selectedPosition);

        if (position == selectedPosition) {
            holder.chipText.setTextColor(holder.itemView.getContext().getColor(R.color.text_primary));
        } else {
            holder.chipText.setTextColor(holder.itemView.getContext().getColor(R.color.text_secondary));
        }

        holder.itemView.setOnClickListener(v -> {
            int old = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(old);
            notifyItemChanged(selectedPosition);
            listener.onCategorySelected(category);
        });
    }

    @Override
    public int getItemCount() { return categories.size(); }

    static class ChipViewHolder extends RecyclerView.ViewHolder {
        final TextView chipText;

        ChipViewHolder(@NonNull View itemView) {
            super(itemView);
            chipText = itemView.findViewById(R.id.chipText);
        }
    }
}
