package com.zorvex.network.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.zorvex.network.R;
import com.zorvex.network.databinding.FragmentHistoryBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.zorvex.network.activity.ResultsActivity;
import com.zorvex.network.adapter.HistoryAdapter;
import com.zorvex.network.manager.PreferencesManager;
import com.zorvex.network.model.SpeedTestResult;
import com.zorvex.network.repository.SpeedTestRepository;
import com.zorvex.network.utils.Constants;
import com.zorvex.network.utils.FormatUtils;
import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private SpeedTestRepository repository;
    private PreferencesManager preferencesManager;
    private HistoryAdapter adapter;
    private List<SpeedTestResult> allResults = new ArrayList<>();
    private String activeFilter = "ALL";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new SpeedTestRepository(requireContext());
        preferencesManager = new PreferencesManager(requireContext());

        adapter = new HistoryAdapter(preferencesManager.isUseMbPerSec(), new HistoryAdapter.OnItemActionListener() {
            @Override
            public void onItemClick(SpeedTestResult result) {
                openResultDetail(result);
            }

            @Override
            public void onDeleteClick(SpeedTestResult result) {
                repository.deleteById(result.getId());
                if (isAdded()) {
                    Toast.makeText(requireContext(), R.string.history_deleted, Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistory.setAdapter(adapter);

        binding.btnClearHistory.setOnClickListener(v -> showClearConfirmDialog());

        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_wifi)) {
                activeFilter = "WIFI";
            } else if (checkedIds.contains(R.id.chip_mobile)) {
                activeFilter = "MOBILE";
            } else {
                activeFilter = "ALL";
            }
            applyFilter();
        });

        repository.getAllResults().observe(getViewLifecycleOwner(), results -> {
            allResults = results != null ? results : new ArrayList<>();
            applyFilter();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null && preferencesManager != null) {
            adapter.setUseMbPerSec(preferencesManager.isUseMbPerSec());
            applyFilter();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void applyFilter() {
        if (binding == null) return;
        boolean hasAny = !allResults.isEmpty();
        binding.btnClearHistory.setVisibility(hasAny ? View.VISIBLE : View.GONE);
        binding.cardHistoryStats.setVisibility(hasAny ? View.VISIBLE : View.GONE);
        binding.chipGroupFilter.setVisibility(hasAny ? View.VISIBLE : View.GONE);

        List<SpeedTestResult> filtered = new ArrayList<>();
        for (SpeedTestResult r : allResults) {
            String type = r.getNetworkType() != null ? r.getNetworkType().toLowerCase() : "";
            if ("WIFI".equals(activeFilter)) {
                if (type.contains("wi-fi") || type.contains("wifi")) filtered.add(r);
            } else if ("MOBILE".equals(activeFilter)) {
                if (type.contains("mobile")) filtered.add(r);
            } else {
                filtered.add(r);
            }
        }

        adapter.setItems(filtered);
        boolean showEmpty = filtered.isEmpty();
        binding.layoutEmptyHistory.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        binding.rvHistory.setVisibility(showEmpty ? View.GONE : View.VISIBLE);

        updateSummaryStats(filtered);
    }

    private void updateSummaryStats(List<SpeedTestResult> list) {
        if (binding == null || list.isEmpty()) return;
        boolean useMb = preferencesManager.isUseMbPerSec();
        double sumDl = 0.0;
        double sumUl = 0.0;
        double bestPing = Double.MAX_VALUE;

        for (SpeedTestResult r : list) {
            sumDl += r.getDownloadMbps();
            sumUl += r.getUploadMbps();
            if (r.getPingMs() > 0 && r.getPingMs() < bestPing) {
                bestPing = r.getPingMs();
            }
        }

        double avgDl = sumDl / list.size();
        double avgUl = sumUl / list.size();
        binding.tvAvgDl.setText(FormatUtils.formatSpeedWithUnit(requireContext(), avgDl, useMb));
        binding.tvAvgUl.setText(FormatUtils.formatSpeedWithUnit(requireContext(), avgUl, useMb));
        binding.tvBestPing.setText(bestPing < Double.MAX_VALUE
                ? FormatUtils.formatLatency(bestPing) + " ms"
                : getString(R.string.dash_value));
    }

    private void showClearConfirmDialog() {
        new MaterialAlertDialogBuilder(requireContext(), R.style.Zorvex_Dialog)
                .setTitle(R.string.history_clear_title)
                .setMessage(R.string.history_clear_message)
                .setNegativeButton(R.string.history_cancel, null)
                .setPositiveButton(R.string.history_clear_confirm, (dialog, which) -> {
                    repository.clearAll();
                    Toast.makeText(requireContext(), R.string.history_cleared, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void openResultDetail(SpeedTestResult result) {
        Intent intent = new Intent(requireContext(), ResultsActivity.class);
        intent.putExtra(Constants.EXTRA_RESULT_ID, result.getId());
        intent.putExtra(Constants.EXTRA_DOWNLOAD_MBPS, result.getDownloadMbps());
        intent.putExtra(Constants.EXTRA_UPLOAD_MBPS, result.getUploadMbps());
        intent.putExtra(Constants.EXTRA_PING_MS, result.getPingMs());
        intent.putExtra(Constants.EXTRA_JITTER_MS, result.getJitterMs());
        intent.putExtra(Constants.EXTRA_TIMESTAMP, result.getTimestamp());
        intent.putExtra(Constants.EXTRA_NETWORK_TYPE, result.getNetworkType());
        intent.putExtra(Constants.EXTRA_SERVER_NAME, result.getServerName());
        intent.putExtra(Constants.EXTRA_DOWNLOAD_BYTES, result.getDownloadBytes());
        intent.putExtra(Constants.EXTRA_UPLOAD_BYTES, result.getUploadBytes());
        intent.putExtra(Constants.EXTRA_DURATION_MS, result.getDurationMs());
        startActivity(intent);
    }
}
