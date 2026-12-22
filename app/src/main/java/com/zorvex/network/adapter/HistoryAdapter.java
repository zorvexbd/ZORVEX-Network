package com.zorvex.network.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.zorvex.network.R;
import com.zorvex.network.databinding.ItemHistoryResultBinding;
import com.zorvex.network.model.SpeedTestResult;
import com.zorvex.network.utils.FormatUtils;
import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ResultViewHolder> {

    public interface OnItemActionListener {
        void onItemClick(SpeedTestResult result);
        void onDeleteClick(SpeedTestResult result);
    }

    private final List<SpeedTestResult> items = new ArrayList<>();
    private final OnItemActionListener listener;
    private boolean useMbPerSec;

    public HistoryAdapter(boolean useMbPerSec, OnItemActionListener listener) {
        this.useMbPerSec = useMbPerSec;
        this.listener = listener;
    }

    public void setItems(List<SpeedTestResult> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public void setUseMbPerSec(boolean useMbPerSec) {
        if (this.useMbPerSec != useMbPerSec) {
            this.useMbPerSec = useMbPerSec;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistoryResultBinding binding = ItemHistoryResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ResultViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ResultViewHolder extends RecyclerView.ViewHolder {
        private final ItemHistoryResultBinding binding;

        ResultViewHolder(ItemHistoryResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SpeedTestResult item) {
            Context ctx = binding.getRoot().getContext();
            String netType = item.getNetworkType() != null ? item.getNetworkType() : "Network";
            binding.tvNetworkType.setText(netType);

            boolean isMobile = netType.toLowerCase().contains("mobile");
            binding.ivNetworkIcon.setImageResource(isMobile ? R.drawable.ic_mobile : R.drawable.ic_wifi);

            binding.tvTimestamp.setText(FormatUtils.formatShortDate(item.getTimestamp()));
            binding.tvItemDl.setText(FormatUtils.formatSpeedWithUnit(ctx, item.getDownloadMbps(), useMbPerSec));
            binding.tvItemUl.setText(FormatUtils.formatSpeedWithUnit(ctx, item.getUploadMbps(), useMbPerSec));
            binding.tvItemPing.setText(FormatUtils.formatLatency(item.getPingMs()) + " ms");
            binding.tvItemJitter.setText(FormatUtils.formatLatency(item.getJitterMs()) + " ms");

            binding.getRoot().setOnClickListener(v -> listener.onItemClick(item));
            binding.btnDeleteItem.setOnClickListener(v -> listener.onDeleteClick(item));
        }
    }
}
