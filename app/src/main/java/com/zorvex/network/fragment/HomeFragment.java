package com.zorvex.network.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.zorvex.network.R;
import com.zorvex.network.databinding.FragmentHomeBinding;
import com.zorvex.network.activity.MainActivity;
import com.zorvex.network.manager.NetworkMonitorManager;
import com.zorvex.network.manager.PreferencesManager;
import com.zorvex.network.model.NetworkDetails;
import com.zorvex.network.model.SpeedTestResult;
import com.zorvex.network.model.TestEndpoint;
import com.zorvex.network.network.EndpointConfig;
import com.zorvex.network.network.NetworkInfoProvider;
import com.zorvex.network.repository.SpeedTestRepository;
import com.zorvex.network.utils.FormatUtils;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private NetworkInfoProvider networkInfoProvider;
    private NetworkMonitorManager networkMonitorManager;
    private PreferencesManager preferencesManager;
    private SpeedTestRepository repository;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        networkInfoProvider = new NetworkInfoProvider(requireContext());
        networkMonitorManager = new NetworkMonitorManager(requireContext());
        preferencesManager = new PreferencesManager(requireContext());
        repository = new SpeedTestRepository(requireContext());

        binding.gaugeHome.setAccentColors(R.color.zv_electric_blue, R.color.zv_neon_purple);
        binding.gaugeHome.setUseMbPerSec(preferencesManager.isUseMbPerSec());
        binding.gaugeHome.setPhaseLabel(getString(R.string.phase_idle), R.color.zv_electric_blue);

        binding.btnStartTest.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openSpeedTestAndStart();
            }
        });

        binding.cardNetworkPreview.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openNetworkTab();
            }
        });

        observeLatestResult();
        refreshNetworkBanner();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (networkMonitorManager != null) {
            networkMonitorManager.startMonitoring(() -> {
                if (binding != null && isAdded()) {
                    refreshNetworkBanner();
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            binding.gaugeHome.setUseMbPerSec(preferencesManager.isUseMbPerSec());
            refreshNetworkBanner();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (networkMonitorManager != null) {
            networkMonitorManager.stopMonitoring();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void observeLatestResult() {
        repository.getLatestResult().observe(getViewLifecycleOwner(), result -> {
            if (binding == null) return;
            bindLatestResult(result);
        });
    }

    private void bindLatestResult(@Nullable SpeedTestResult result) {
        boolean useMb = preferencesManager.isUseMbPerSec();
        String unit = getString(useMb ? R.string.unit_mbs : R.string.unit_mbps);
        binding.tvHomeDlUnit.setText(unit);
        binding.tvHomeUlUnit.setText(unit);
        binding.gaugeHome.setUseMbPerSec(useMb);

        if (result == null) {
            binding.gaugeHome.setSpeed(0.0, false);
            binding.gaugeHome.setPhaseLabel(getString(R.string.phase_idle), R.color.zv_electric_blue);
            binding.tvHomePing.setText(R.string.dash_value);
            binding.tvHomeDownload.setText(R.string.dash_value);
            binding.tvHomeUpload.setText(R.string.dash_value);
            binding.tvHomeLastTested.setText(R.string.home_ready_subtitle);
            return;
        }

        binding.gaugeHome.setSpeed(result.getDownloadMbps(), true);
        binding.gaugeHome.setPhaseLabel(getString(R.string.label_download), R.color.zv_electric_blue);
        binding.tvHomePing.setText(FormatUtils.formatLatency(result.getPingMs()));
        binding.tvHomeDownload.setText(FormatUtils.formatSpeed(result.getDownloadMbps(), useMb));
        binding.tvHomeUpload.setText(FormatUtils.formatSpeed(result.getUploadMbps(), useMb));
        binding.tvHomeLastTested.setText(
                getString(R.string.home_last_test, FormatUtils.formatRelativeTime(result.getTimestamp())));
    }

    private void refreshNetworkBanner() {
        if (binding == null || !isAdded()) return;
        NetworkDetails details = networkInfoProvider.collectDetails();
        TestEndpoint endpoint = EndpointConfig.resolveActiveEndpoint(preferencesManager);

        if (!details.isConnected()) {
            binding.pillStatus.setBackgroundResource(R.drawable.bg_status_pill_offline);
            binding.dotStatus.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.zv_status_offline));
            binding.tvStatusLabel.setText(R.string.status_disconnected);
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.zv_status_offline));
        } else if (details.isInternetValidated()) {
            binding.pillStatus.setBackgroundResource(R.drawable.bg_status_pill_online);
            binding.dotStatus.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.zv_status_online));
            binding.tvStatusLabel.setText(R.string.status_connected);
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.zv_status_online));
        } else {
            binding.pillStatus.setBackgroundResource(R.drawable.bg_status_pill_warning);
            binding.dotStatus.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.zv_status_warning));
            binding.tvStatusLabel.setText(R.string.status_unvalidated);
            binding.tvStatusLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.zv_status_warning));
        }

        binding.tvHomeConnType.setText(details.getTransportType());
        binding.ivHomeConnIcon.setImageResource(details.isWifi() ? R.drawable.ic_wifi : R.drawable.ic_mobile);

        String sub;
        if (details.isWifi() && !details.getWifiBand().isEmpty()) {
            sub = details.getWifiBand() + (details.getWifiLinkSpeedMbps() > 0
                    ? " • " + details.getWifiLinkSpeedMbps() + " Mbps link" : "");
        } else if (details.isConnected()) {
            sub = details.isMetered() ? "Metered connection" : "Unmetered connection";
        } else {
            sub = getString(R.string.err_no_connection);
        }
        binding.tvHomeConnSub.setText(sub);

        binding.tvHomeIpChip.setText(
                !details.getLocalIpv4().isEmpty() ? details.getLocalIpv4() : getString(R.string.dash_value));
        binding.tvHomeServer.setText(endpoint.getDisplayName());
        binding.tvHomeDns.setText(
                !details.getDnsServers().isEmpty() ? details.getDnsServers() : getString(R.string.network_unavailable));
        if (details.isWifi() && details.getWifiLinkSpeedMbps() > 0) {
            binding.tvHomeLinkSpeed.setText(details.getWifiLinkSpeedMbps() + " Mbps");
        } else if (details.getDownCapacityKbps() > 0) {
            binding.tvHomeLinkSpeed.setText((details.getDownCapacityKbps() / 1000) + " Mbps est.");
        } else {
            binding.tvHomeLinkSpeed.setText(R.string.network_unavailable);
        }
    }
}
