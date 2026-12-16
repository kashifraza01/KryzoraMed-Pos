package com.pos.premium.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.pos.premium.R;
import com.pos.premium.data.model.DashboardStat;

public class StatCardAdapter extends ListAdapter<DashboardStat, StatCardAdapter.StatViewHolder> {

    private static final DiffUtil.ItemCallback<DashboardStat> DIFF_CALLBACK = new DiffUtil.ItemCallback<DashboardStat>() {
        @Override
        public boolean areItemsTheSame(@NonNull DashboardStat oldItem, @NonNull DashboardStat newItem) {
            return oldItem.getTitle().equals(newItem.getTitle());
        }

        @Override
        public boolean areContentsTheSame(@NonNull DashboardStat oldItem, @NonNull DashboardStat newItem) {
            return oldItem.getValue().equals(newItem.getValue());
        }
    };

    public StatCardAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public StatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stat_card, parent, false);
        return new StatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class StatViewHolder extends RecyclerView.ViewHolder {
        private final ImageView iconView;
        private final TextView valueText;
        private final TextView titleText;
        private final TextView changeText;

        StatViewHolder(@NonNull View itemView) {
            super(itemView);
            iconView = itemView.findViewById(R.id.statIcon);
            valueText = itemView.findViewById(R.id.statValue);
            titleText = itemView.findViewById(R.id.statTitle);
            changeText = itemView.findViewById(R.id.statChangeText);
        }

        void bind(DashboardStat stat) {
            iconView.setImageResource(stat.getIconResId());
            valueText.setText(stat.getValue());
            titleText.setText(stat.getTitle());

            if (stat.getChangePercentage() > 0) {
                String changeStr = (stat.isPositiveChange() ? "+" : "-") +
                        String.format("%.1f%%", stat.getChangePercentage());
                changeText.setText(changeStr);
                changeText.setTextColor(itemView.getContext().getColor(
                        stat.isPositiveChange() ? R.color.success : R.color.error));
                changeText.setVisibility(View.VISIBLE);
            } else {
                changeText.setVisibility(View.GONE);
            }

            
            if (stat.getBackgroundResId() != 0) {
                itemView.setBackgroundResource(stat.getBackgroundResId());
            }
        }
    }
}
